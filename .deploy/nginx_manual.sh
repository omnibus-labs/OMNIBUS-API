# Amazon Linux 2023
# nginx 공식 저장소 등록
sudo tee /etc/yum.repos.d/nginx.repo <<'EOF'
[nginx-stable]
name=nginx stable repo
baseurl=http://nginx.org/packages/amzn/2023/$basearch/
gpgcheck=1
enabled=1
gpgkey=https://nginx.org/keys/nginx_signing.key
module_hotfixes=true
priority=9
EOF

# 설치
sudo dnf clean all
sudo dnf install -y nginx
nginx -v

# 시스템 등록
sudo systemctl start nginx
sudo systemctl status nginx

# conf.d/api.conf 작성
# conf.d/api.conf 작성

# https
sudo dnf install certbot python3-certbot-nginx

# 1. Nginx가 80 포트를 사용하고 있으니 잠시 중단
sudo systemctl stop nginx

# 2. 'certonly'와 'standalone' 옵션으로 인증서만 발급
# api.aunai.kr 을 실제 도메인으로 변경
sudo certbot certonly --standalone -d api.aunai.kr

# 3. Nginx를 다시 시작
sudo systemctl start nginx


# conf.d/api.aunai.kr.cert.conf 작성
# conf.d/api.aunai.kr.cert.conf 작성

# conf.d/api.conf 삭제
# conf.d/api.conf 삭제

# conf.d/api.aunai.kr.conf 작성
# conf.d/api.aunai.kr.conf 작성

sudo vi /etc/letsencrypt/renewal/api.aunai.kr.conf

#파일 맨 아래에 추가
pre_hook = systemctl stop nginx
post_hook = systemctl start nginx

sudo crontab -e

#파일 맨 아래에 추가
0 3 * * * certbot renew --quiet

sudo certbot renew --dry-run
