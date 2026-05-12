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
