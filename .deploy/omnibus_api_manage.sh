#!/bin/bash
# =============================================================
# OMNIBUS - EC2 Memory & System Management Script
# Copyright (c) 2026 LSH. All rights reserved.
#
# Unauthorized copying, modification, distribution, or use
# of this software, via any medium, is strictly prohibited.
# =============================================================

set -euo pipefail

readonly SCRIPT_VERSION="1.0.0"
readonly SCRIPT_NAME=$(basename "$0")
readonly HOST=$(hostname)

readonly MEM_WARN_THRESHOLD=70
readonly MEM_CRITICAL_THRESHOLD=85
readonly MEM_EMERGENCY_THRESHOLD=95
readonly DISK_WARN_THRESHOLD=75
readonly DISK_CRITICAL_THRESHOLD=90
readonly SWAP_WARN_THRESHOLD=50

readonly LOG_DIR="/var/log/omnibus"
readonly LOG_FILE="${LOG_DIR}/api.log"
readonly LOG_MAX_SIZE_MB=100
readonly LOG_KEEP_DAYS=30

readonly DOCKER_SERVICES=("redis" "omnibus")

# ── 로깅 ──────────────────────────────────────────────────────
setup_logging() {
    mkdir -p "$LOG_DIR"
    if [[ -f "$LOG_FILE" ]]; then
        local size_mb
        size_mb=$(du -m "$LOG_FILE" | cut -f1)
        if (( size_mb >= LOG_MAX_SIZE_MB )); then
            mv "$LOG_FILE" "${LOG_FILE}.$(date '+%Y%m%d_%H%M%S')"
            find "$LOG_DIR" -name "*.log.*" -mtime "+${LOG_KEEP_DAYS}" -delete
        fi
    fi
}

log() {
    local level="$1"
    local message="$2"
    local ts
    ts=$(date '+%Y-%m-%d %H:%M:%S')
    echo "[${ts}] [${level}] [${HOST}] ${message}" | tee -a "$LOG_FILE"
}

log_info()      { log "INFO     " "$1"; }
log_warn()      { log "WARN     " "$1"; }
log_critical()  { log "CRITICAL " "$1"; }
log_emergency() { log "EMERGENCY" "$1"; }

# ── 메모리 수집 ────────────────────────────────────────────────
get_memory_info() {
    local mem_total mem_available swap_total swap_free
    mem_total=$(awk '/^MemTotal:/    {print $2}' /proc/meminfo)
    mem_available=$(awk '/^MemAvailable:/ {print $2}' /proc/meminfo)
    swap_total=$(awk '/^SwapTotal:/ {print $2}' /proc/meminfo)
    swap_free=$(awk '/^SwapFree:/   {print $2}' /proc/meminfo)

    local mem_used mem_used_pct
    mem_used=$(( mem_total - mem_available ))
    mem_used_pct=$(( mem_used * 100 / mem_total ))

    local swap_used_pct=0
    if (( swap_total > 0 )); then
        local swap_used
        swap_used=$(( swap_total - swap_free ))
        swap_used_pct=$(( swap_used * 100 / swap_total ))
    fi

    echo "${mem_total} ${mem_available} ${mem_used} ${mem_used_pct} ${swap_total} ${swap_used_pct}"
}

get_disk_info() {
    df / | awk 'NR==2 {gsub(/%/,""); print $5}'
}

# ── 메모리 정리 액션 ───────────────────────────────────────────

action_drop_caches() {
    log_info "PageCache 해제 시작..."
    sync
    echo 1 > /proc/sys/vm/drop_caches
    log_info "PageCache 해제 완료"
}

action_docker_cleanup() {
    log_warn "Docker 리소스 정리 시작..."

    local stopped
    stopped=$(docker ps -aq --filter "status=exited" 2>/dev/null | wc -l)
    if (( stopped > 0 )); then
        docker container prune -f > /dev/null 2>&1
        log_warn "멈춘 컨테이너 ${stopped}개 정리 완료"
    fi

    local dangling
    dangling=$(docker images -q --filter "dangling=true" 2>/dev/null | wc -l)
    if (( dangling > 0 )); then
        docker image prune -f > /dev/null 2>&1
        log_warn "댕글링 이미지 ${dangling}개 정리 완료"
    fi

    docker volume prune -f > /dev/null 2>&1
    log_warn "Docker 리소스 정리 완료"
}

action_restart_service() {
    local service="$1"
    log_critical "서비스 재시작 중: ${service}"

    if docker compose ps "$service" 2>/dev/null | grep -q "running"; then
        docker compose restart "$service"
        sleep 5

        local retries=0
        while (( retries < 12 )); do
            if docker compose ps "$service" 2>/dev/null | grep -q "healthy\|running"; then
                log_info "서비스 ${service} 재시작 완료"
                return 0
            fi
            sleep 5
            retries=$(( retries + 1 ))
        done
        log_critical "서비스 ${service} 헬스체크 실패 - 수동 확인 필요"
        return 1
    fi
}

action_emergency_oom() {
    log_emergency "비상 OOM 처리 시작"

    local top_procs
    top_procs=$(ps aux --sort=-%mem | head -6 | tail -5)
    log_emergency "메모리 상위 프로세스:"
    echo "${top_procs}" | tee -a "$LOG_FILE"
}

# ── 모니터링 ───────────────────────────────────────────────────
monitor() {
    setup_logging
    log_info "====== 모니터링 시작 (v${SCRIPT_VERSION}) ======"

    local mem_total mem_available mem_used mem_used_pct swap_total swap_used_pct
    read -r mem_total mem_available mem_used mem_used_pct swap_total swap_used_pct \
        <<< "$(get_memory_info)"

    local disk_used_pct
    disk_used_pct=$(get_disk_info)

    local mem_total_mb mem_used_mb mem_available_mb
    mem_total_mb=$(( mem_total / 1024 ))
    mem_used_mb=$(( mem_used / 1024 ))
    mem_available_mb=$(( mem_available / 1024 ))

    log_info "MEM: ${mem_used_mb}MB / ${mem_total_mb}MB (${mem_used_pct}%) | 여유: ${mem_available_mb}MB"
    log_info "SWAP: ${swap_used_pct}% | DISK: ${disk_used_pct}%"

    if (( mem_used_pct >= MEM_EMERGENCY_THRESHOLD )); then
        log_emergency "MEM ${mem_used_pct}% - 비상 조치 실행"
        action_drop_caches
        action_docker_cleanup
        action_emergency_oom

    elif (( mem_used_pct >= MEM_CRITICAL_THRESHOLD )); then
        log_critical "MEM ${mem_used_pct}% - 긴급 정리 실행"
        action_drop_caches
        action_docker_cleanup

    elif (( mem_used_pct >= MEM_WARN_THRESHOLD )); then
        log_warn "MEM ${mem_used_pct}% - 캐시 해제 실행"
        action_drop_caches

    else
        log_info "MEM 정상 (${mem_used_pct}%)"
    fi

    if (( swap_used_pct >= SWAP_WARN_THRESHOLD )); then
        log_warn "SWAP ${swap_used_pct}% - RAM 증설을 권장합니다"
    fi

    if (( disk_used_pct >= DISK_CRITICAL_THRESHOLD )); then
        log_critical "DISK ${disk_used_pct}% - 긴급 정리 실행"
        find /var/lib/docker/containers -name "*.log" -size +100M \
            -exec truncate -s 50M {} \; 2>/dev/null || true

    elif (( disk_used_pct >= DISK_WARN_THRESHOLD )); then
        log_warn "DISK ${disk_used_pct}% - 용량 확인 필요"
    fi

    log_info "====== 모니터링 완료 ======"
}

# ── 헬스체크 ───────────────────────────────────────────────────
healthcheck() {
    setup_logging
    log_info "====== 헬스체크 시작 ======"

    for service in "${DOCKER_SERVICES[@]}"; do
        local status
        status=$(docker inspect "$service" \
            --format '{{.State.Health.Status}}' 2>/dev/null \
            || docker inspect "$service" \
            --format '{{.State.Status}}' 2>/dev/null \
            || echo "unknown")

        case "$status" in
            healthy|running)
                log_info "[${service}]: 정상 (${status})"
                ;;
            unhealthy)
                log_critical "[${service}]: 비정상 감지 - 재시작 중"
                action_restart_service "$service"
                ;;
            exited|dead)
                log_critical "[${service}]: 중단됨 - 재기동 중"
                docker compose start "$service" 2>/dev/null || \
                    docker compose up -d "$service" 2>/dev/null || true
                ;;
            *)
                log_warn "[${service}]: 상태 미확인 (${status})"
                ;;
        esac
    done

    log_info "====== 헬스체크 완료 ======"
}

# ── 리포트 ─────────────────────────────────────────────────────
report() {
    echo "=================================================="
    echo "  EC2 시스템 리포트 | 호스트: ${HOST}"
    echo "  $(date '+%Y-%m-%d %H:%M:%S')"
    echo "=================================================="
    echo ""
    echo "[ 메모리 현황 ]"
    free -h
    echo ""
    echo "[ 디스크 현황 ]"
    df -h /
    echo ""
    echo "[ Docker 서비스 목록 ]"
    docker compose ps 2>/dev/null || echo "Docker Compose 없음"
    echo ""
    echo "[ 메모리 상위 5개 프로세스 ]"
    ps aux --sort=-%mem | head -6
    echo ""
    echo "[ 최근 로그 20줄 ]"
    tail -20 "$LOG_FILE" 2>/dev/null || echo "로그 없음"
    echo "=================================================="
}

# ── Swap 설정 ──────────────────────────────────────────────────
setup_swap() {
    if swapon --show | grep -q '/swapfile'; then
        log_info "Swap이 이미 설정되어 있습니다"
        return 0
    fi

    local free_gb
    free_gb=$(df / | awk 'NR==2 {print int($4/1024/1024)}')
    if (( free_gb < 3 )); then
        log_critical "디스크 여유 공간 부족 (${free_gb}GB) - Swap 생성 중단"
        return 1
    fi

    log_info "Swap 파일 2GB 생성 중..."
    fallocate -l 2G /swapfile
    chmod 600 /swapfile
    mkswap /swapfile
    swapon /swapfile

    grep -q '/swapfile' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab

    sysctl -w vm.swappiness=10
    grep -q 'vm.swappiness' /etc/sysctl.conf || echo 'vm.swappiness=10' >> /etc/sysctl.conf

    log_info "Swap 설정 완료 (2GB, swappiness=10)"
}

# ── PATH 등록 ──────────────────────────────────────────────────
install_path() {
    local target="/usr/local/bin/omnibus"
    local script_path
    script_path=$(realpath "$0")

    if [[ ! -f "$script_path" ]]; then
        echo "오류: 스크립트 경로를 확인할 수 없습니다" >&2
        return 1
    fi

    cp "$script_path" "$target"
    chmod +x "$target"

    echo "설치 완료: ${target}"
    echo "이제 어디서든 아래 명령어를 사용할 수 있습니다:"
    echo ""
    echo "  omnibus monitor"
    echo "  omnibus healthcheck"
    echo "  omnibus docker-cleanup"
    echo "  omnibus report"
    echo "  omnibus setup-swap"
    echo "  omnibus install-cron"
}

# ── Crontab 등록 ───────────────────────────────────────────────
install_cron() {
    local omnibus_bin="/usr/local/bin/omnibus"
    local script_path
    script_path=$(realpath "$0")

    # PATH 등록된 경우 omnibus 커맨드 사용, 아니면 스크립트 경로 사용
    local cron_cmd
    if [[ -f "$omnibus_bin" ]]; then
        cron_cmd="$omnibus_bin"
    else
        cron_cmd="$script_path"
    fi

    crontab -l 2>/dev/null | grep -v "omnibus_api_manage\|/usr/local/bin/omnibus" | crontab - || true

    (crontab -l 2>/dev/null; cat <<EOF
# omnibus: 1분마다 메모리/디스크 모니터링
* * * * * $cron_cmd monitor >> /var/log/omnibus/cron.log 2>&1
# omnibus: 2분마다 Docker 헬스체크
*/2 * * * * $cron_cmd healthcheck >> /var/log/omnibus/cron.log 2>&1
# omnibus: 매일 새벽 3시 Docker 리소스 정리
0 3 * * * $cron_cmd docker-cleanup >> /var/log/omnibus/cron.log 2>&1
EOF
    ) | crontab -

    log_info "Crontab 등록 완료 (실행 경로: ${cron_cmd})"
    crontab -l
}

# ── 진입점 ─────────────────────────────────────────────────────
case "${1:-help}" in
    monitor)        monitor ;;
    healthcheck)    healthcheck ;;
    docker-cleanup) action_docker_cleanup ;;
    report)         report ;;
    setup-swap)     setup_swap ;;
    install-path)   install_path ;;
    install-cron)   install_cron ;;
    help|*)
        cat << 'BANNER'
 ██████╗ ███╗   ███╗███╗   ██╗██╗██████╗ ██╗   ██╗███████╗
██╔═══██╗████╗ ████║████╗  ██║██║██╔══██╗██║   ██║██╔════╝
██║   ██║██╔████╔██║██╔██╗ ██║██║██████╔╝██║   ██║███████╗
██║   ██║██║╚██╔╝██║██║╚██╗██║██║██╔══██╗██║   ██║╚════██║
╚██████╔╝██║ ╚═╝ ██║██║ ╚████║██║██████╔╝╚██████╔╝███████║
 ╚═════╝ ╚═╝     ╚═╝╚═╝  ╚═══╝╚═╝╚═════╝  ╚═════╝ ╚══════╝

Copyright (c) 2026 LSH. All rights reserved.
BANNER
        echo "사용법: omnibus <명령어>"
        echo "       $(basename "$0") <명령어>"
        echo ""
        echo "명령어 목록:"
        echo "  monitor        메모리/디스크 감시 및 자동 정리"
        echo "  healthcheck    Docker 서비스 상태 감시 및 자동 복구"
        echo "  docker-cleanup Docker 불필요 리소스 정리"
        echo "  report         시스템 현황 즉시 출력 (콘솔)"
        echo "  setup-swap     Swap 파일 생성 (최초 1회, root 필요)"
        echo "  install-path   /usr/local/bin/omnibus 에 설치 (root 필요)"
        echo "  install-cron   Crontab 자동 등록 (root 필요)"
        echo ""
        ;;
esac
