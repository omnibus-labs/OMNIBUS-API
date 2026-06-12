```text
 ██████╗ ███╗   ███╗███╗   ██╗██╗██████╗ ██╗   ██╗███████╗
██╔═══██╗████╗ ████║████╗  ██║██║██╔══██╗██║   ██║██╔════╝
██║   ██║██╔████╔██║██╔██╗ ██║██║██████╔╝██║   ██║███████╗
██║   ██║██║╚██╔╝██║██║╚██╗██║██║██╔══██╗██║   ██║╚════██║
╚██████╔╝██║ ╚═╝ ██║██║ ╚████║██║██████╔╝╚██████╔╝███████║
 ╚═════╝ ╚═╝     ╚═╝╚═╝  ╚═══╝╚═╝╚═════╝  ╚═════╝ ╚══════╝
```

> 🚀 **Omnibus API Server**
> Docker Compose 기반 로컬 실행 환경입니다.

---

## 1. 실행 환경

본 프로젝트는 Docker Compose를 사용하여 아래 서비스를 함께 실행합니다.

| Service | Container | Port | Description |
| --- | --- | --- | --- |
| Omnibus API | `omnibus` | `8808` | Spring Boot 기반 API 서버 |
| MySQL | `mysql` | `3306` | 메인 RDB |
| Redis | `redis` | `6379` | 캐시 및 세션 저장소 |
| MinIO | `minio` | `8091`, `8092` | S3 호환 오브젝트 스토리지 |

---

## 2. 사전 준비

### Docker 설치 확인

```bash
docker --version
docker compose version
```

### GHCR 로그인

Omnibus API 이미지는 GitHub Container Registry에서 pull합니다.

```bash
docker login ghcr.io -u <GITHUB_USERNAME> --password-stdin
```

PowerShell 예시:

```powershell
$env:GHCR_TOKEN="<GITHUB_ACCESS_TOKEN>"
$env:GHCR_TOKEN | docker login ghcr.io -u <GITHUB_USERNAME> --password-stdin
```

> `GITHUB_ACCESS_TOKEN`은 `read:packages` 권한이 필요합니다.

---

## 3. Docker 이미지 Pull

```bash
docker pull ghcr.io/aunai-dev/omnibus-local:latest
```

정상적으로 pull되면 아래와 같은 이미지가 로컬에 생성됩니다.

```text
docker pull ghcr.io/aunai-dev/omnibus-local:latest
```

확인:

```bash
docker image ls ghcr.io/aunai-dev/omnibus-local
```

---

## 4. Docker Compose 설정

프로젝트의 `.docker` 또는 실행 디렉터리에 `docker-compose.yml` 파일을 생성합니다.

```yaml
name: omnibus

services:
  s3:
    image: minio/minio
    container_name: minio
    network_mode: "service:mysql"
    environment:
      MINIO_ROOT_USER: testUser
      MINIO_ROOT_PASSWORD: testUser
    volumes:
      - /minio:/data
    depends_on:
      mysql:
        condition: service_healthy
    deploy:
      resources:
        limits:
          memory: 256M
        reservations:
          memory: 256M
    command: server /data --address ":8091" --console-address ":8092"

  redis:
    image: redis:6.2.6-alpine
    container_name: redis
    network_mode: "service:mysql"
    command: redis-server /usr/local/etc/redis/redis.conf
    volumes:
      - /redis/data:/data
      - /redis/redis.conf:/usr/local/etc/redis/redis.conf
    depends_on:
      mysql:
        condition: service_healthy
    deploy:
      resources:
        limits:
          memory: 150M
        reservations:
          memory: 100M
    restart: always

  mysql:
    image: mysql:8.0
    container_name: mysql
    ports:
      - "3306:3306"
      - "6379:6379"
      - "8092:8092"
      - "8091:8091"
      - "8808:8808"
    environment:
      MYSQL_ROOT_PASSWORD: "<MYSQL_ROOT_PASSWORD>"
      MYSQL_DATABASE: omnibus
      TZ: Asia/Seoul
    command:
      - --default-authentication-plugin=mysql_native_password
      - --character-set-server=utf8mb4
      - --collation-server=utf8mb4_unicode_ci
    healthcheck:
      test: ["CMD-SHELL", "mysql -h 127.0.0.1 -uroot -p$${MYSQL_ROOT_PASSWORD} -e 'SELECT 1' omnibus"]
      interval: 5s
      timeout: 3s
      retries: 20
      start_period: 20s

  omnibus:
    image: ghcr.io/aunai-dev/omnibus-local:latest
    container_name: omnibus
    network_mode: "service:mysql"
    deploy:
      resources:
        limits:
          memory: 812M
        reservations:
          memory: 300M
    depends_on:
      mysql:
        condition: service_healthy
```

> `network_mode: "service:mysql"`을 사용하기 때문에 `omnibus`, `redis`, `minio`는 `mysql` 컨테이너의 네트워크 네임스페이스를 공유합니다.
> 따라서 외부로 노출할 포트는 `mysql` 서비스의 `ports`에 함께 정의합니다.

---

## 5. 실행 방법

### 전체 서비스 실행

```bash
docker compose up -d
```

### 실행 상태 확인

```bash
docker compose ps
```

정상 실행 예시:

```text
NAME      STATUS
mysql     Up (healthy)
redis     Up
minio     Up
omnibus   Up
```

### 로그 확인

```bash
docker logs -f omnibus
```

또는 전체 로그 확인:

```bash
docker compose logs -f
```

---

## 6. API 접속 정보

| 항목 | URL |
| --- | --- |
| Omnibus API | `http://localhost:8808` |
| MySQL | `localhost:3306` |
| Redis | `localhost:6379` |
| MinIO API | `http://localhost:8091` |
| MinIO Console | `http://localhost:8092` |

---

## 7. Seed 데이터 실행

초기 데이터가 필요한 경우 `omnibus-seed.jar`를 일회성으로 실행합니다.

### 1. 실행 중인 Omnibus API 중지

```bash
docker compose stop omnibus
```

### 2. Seed JAR 일회성 실행

```bash
docker compose run --rm --no-deps --entrypoint "java" omnibus -jar /app/omnibus-seed.jar
```

### 3. Omnibus API 재실행

```bash
docker compose up -d omnibus
```

### 한 번에 실행

```bash
docker compose stop omnibus
docker compose run --rm --no-deps omnibus java -jar omnibus-seed.jar
docker compose up -d omnibus
```

---
