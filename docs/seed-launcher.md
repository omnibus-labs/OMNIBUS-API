# OMNIBUS · SEED LAUNCHER

OMNIBUS Seed Launcher는  
애플리케이션 **최초 기동 시 필수 시드 데이터**를 구성하기 위한 전용 런처 모듈입니다.

리소스 스캔 → 도메인 변환 → 스토리지 적재 → DB 벌크 저장까지  
초기 데이터 파이프라인을 **일관되고 안정적으로** 수행합니다.

────────────────────────────────────────

## 🎯 Purpose

- 애플리케이션 초기 상태에서 반드시 필요한 **기준 데이터 자동 구성**
- 리소스 기반 초기화 로직을 **운영 서비스와 명확히 분리**
- 대량 데이터 처리 시 **성능 및 정합성 확보**

────────────────────────────────────────

## 🧩 Core Responsibilities

### A. Resource → Storage Pipeline

[ Resource ]  
   ↓  
[ Domain Mapping ]  
   ↓  
[ Object Storage (S3 / MinIO) ]

- A-1. Seed Launcher에 포함된 리소스 탐색
- A-2. 탐색된 리소스를 도메인 객체로 변환
- A-3. 리소스 유형별로 버킷을 분리하여 Object Storage(S3 / MinIO)에 저장

────────────────────────────────────────

### B. Domain → Database Pipeline (Bulk)

[ Domain Object ]  
   ↓  
[ Batch / Bulk Query ]  
   ↓  
[ Database ]

- B-1. 리소스 도메인 객체 (Asset) 벌크 저장
- B-2. 인테리어 도메인 하위 계층 (Interior) 벌크 저장
- B-3. 데코레이션 도메인 하위 계층 (DoorDecoration) 벌크 저장

※ 모든 DB 저장 로직은 **Bulk Query 기반**으로 수행되며  
  초기 기동 성능을 최우선으로 고려합니다.

────────────────────────────────────────

## 🐳 Docker Execution

### 1. Image Pull

docker pull ncsual/omnibus:latest

────────────────────────────────────────

### 2. Container Run

docker run -d \
  --name omnibus \
  --network=host \
  ncsual/omnibus:latest

또는 docker-compose 기반 실행 가능

────────────────────────────────────────

### 3. Container Access

docker exec -it omnibus bash

────────────────────────────────────────

### 4. Seed Launcher 실행

java -jar omnibus-seed.jar

────────────────────────────────────────

## 🖥 Execution Output

────────────────────────────────────────

## 📌 Notes

- 본 모듈은 **단발성 실행**을 전제로 설계되었습니다.
- 운영 API 또는 서비스 런처와 **함께 구동하지 않습니다**.
- CI/CD 또는 Infra 초기 구성 단계에서 사용을 권장합니다.

────────────────────────────────────────
