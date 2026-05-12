# omnibus 운영 가이드

## 개요

EC2 인스턴스의 메모리/디스크를 자동 감시하고, 임계값 초과 시 자동 정리하는 운영 자동화 스크립트입니다.
`install-path` 명령으로 `/usr/local/bin/omnibus`에 등록하면 어디서든 `omnibus <command>`로 실행할 수 있습니다.

---

## 배포 순서 (최초 1회)

```bash
# 1. 실행 권한 부여
chmod +x omnibus_api_manage.sh

# 2. PATH 등록 (root 필요) → 이후 omnibus 명령으로 사용 가능
sudo ./omnibus_api_manage.sh install-path

# 3. Swap 설정 (root 필요)
sudo omnibus setup-swap

# 4. Crontab 등록 (root 필요)
sudo omnibus install-cron

# 5. 즉시 상태 확인
omnibus report

# 6. 로그 실시간 모니터링
tail -f /var/log/omnibus/api.log
```

---

## 명령어 요약

| 명령어 | 역할 |
|---|---|
| `omnibus monitor` | 메모리/디스크 감시 및 자동 정리 |
| `omnibus healthcheck` | Docker 서비스 상태 감시 및 자동 복구 |
| `omnibus docker-cleanup` | Docker 불필요 리소스 정리 |
| `omnibus report` | 시스템 현황 즉시 출력 (콘솔) |
| `omnibus setup-swap` | Swap 파일 생성 (최초 1회, root) |
| `omnibus install-path` | `/usr/local/bin/omnibus`에 설치 (root) |
| `omnibus install-cron` | Crontab 자동 등록 (root) |

---

## 임계값 설정

```
MEM_WARN_THRESHOLD      = 70%   → 경고
MEM_CRITICAL_THRESHOLD  = 85%   → 긴급
MEM_EMERGENCY_THRESHOLD = 95%   → 비상
DISK_WARN_THRESHOLD     = 75%
DISK_CRITICAL_THRESHOLD = 90%
SWAP_WARN_THRESHOLD     = 50%
```

---

## 명령어별 상세 설명

### install-path

스크립트를 `/usr/local/bin/omnibus`로 복사해 PATH에 등록합니다. **최초 1회만 실행합니다.**

```bash
sudo ./omnibus_api_manage.sh install-path
```

설치 후 확인:
```bash
which omnibus        # /usr/local/bin/omnibus
omnibus report
```

> PATH 등록 후 `install-cron`을 실행하면 Crontab이 자동으로 `omnibus` 명령을 사용합니다.

---

### monitor

1분마다 Crontab으로 실행됩니다. 메모리·스왑·디스크를 측정하고 임계값에 따라 자동 조치합니다.

| 메모리 수준 | 조치 |
|---|---|
| 70% 이상 | PageCache 해제 |
| 85% 이상 | PageCache 해제 + Docker 리소스 정리 |
| 95% 이상 | 위 전부 + 메모리 상위 프로세스 기록 |

**결과 확인:**
```bash
tail -f /var/log/omnibus/api.log
```

**로그 예시:**
```
[2026-05-11 06:00:01] [INFO     ] [ip-10-0-1-5] MEM: 1400MB / 1900MB (73%) | avail: 500MB
[2026-05-11 06:00:01] [WARN     ] [ip-10-0-1-5] MEM 73% - drop caches
[2026-05-11 06:00:01] [INFO     ] [ip-10-0-1-5] PageCache release complete
```

---

### healthcheck

2분마다 Crontab으로 실행됩니다. `redis`, `omnibus` 컨테이너 상태를 확인하고 이상 시 자동 재시작합니다.

| 컨테이너 상태 | 조치 |
|---|---|
| `healthy` / `running` | 정상 로그 기록 |
| `unhealthy` | `docker compose restart` 실행 |
| `exited` / `dead` | `docker compose up -d` 실행 |

재시작 후 최대 60초(5초 간격 × 12회) 동안 헬스체크를 재확인합니다.

**결과 확인:**
```bash
tail -f /var/log/omnibus/api.log
# Crontab 실행 오류는 아래에서 확인
tail -f /var/log/omnibus/cron.log
```

---

### docker-cleanup

매일 새벽 3시 Crontab으로 실행됩니다.

- 종료된 컨테이너 (`status=exited`) 삭제
- 댕글링 이미지 (`dangling=true`) 삭제
- 미사용 볼륨 삭제
  **결과 확인:**
```bash
tail -f /var/log/omnibus/api.log
```

---

### report

즉시 실행해서 콘솔에 현황을 출력합니다. Crontab 등록 없이 수동으로 씁니다.

```bash
omnibus report
```

출력 항목: 메모리 현황, 디스크 현황, Docker 서비스 목록, 메모리 상위 5개 프로세스, 최근 로그 20줄

**결과 확인:** 콘솔 직접 출력 (파일에 기록하지 않음)

---

### setup-swap

Swap 파일을 생성합니다. **최초 1회만 실행합니다.**

- `/swapfile` 2GB 생성
- `/etc/fstab`에 등록 (재부팅 후에도 유지)
- `vm.swappiness=10` 설정 (메모리 우선 사용)
- 디스크 여유 공간 3GB 미만이면 생성 중단
```bash
sudo omnibus setup-swap
```

**확인:**
```bash
swapon --show
cat /proc/sys/vm/swappiness   # 10 이면 정상
```

---

### install-cron

Crontab을 자동 등록합니다. PATH 등록(`install-path`) 완료 후 실행하면 `omnibus` 명령으로 등록됩니다.

```bash
sudo omnibus install-cron
```

등록되는 Crontab:
```
* * * * *   omnibus monitor          → 1분마다
*/2 * * * * omnibus healthcheck      → 2분마다
0 3 * * *   omnibus docker-cleanup   → 매일 새벽 3시
```

**확인:**
```bash
crontab -l
```

---

## 로그 파일 위치

| 파일 | 내용 |
|---|---|
| `/var/log/omnibus/api.log` | monitor / healthcheck / docker-cleanup 실행 로그 |
| `/var/log/omnibus/cron.log` | Crontab 실행 stdout/stderr |

로그는 **100MB 초과 시 자동 로테이션**되며, 30일 지난 파일은 자동 삭제됩니다.

```bash
# 실시간 로그 확인
tail -f /var/log/omnibus/api.log

# 에러만 필터
grep -E "CRITICAL|EMERGENCY" /var/log/omnibus/api.log
```
