# ADR-321: 유료 기능 리워드 소비를 purchase_type 하나로 분기한다

| 항목 | 내용 |
|---|---|
| 상태 | Proposed |
| 작성일 | 2026-10-03 |
| 결정권자 | NCSUAL |
| 협의 | doyooning |
| 공유 대상 | 백엔드·앱 팀 |
| 관련 Issue | #321 |
| 대체 | 없음 |

## 1. 배경 (Context)

AdMob SSV 콜백 하나로 여러 유료 기능을 구분해야 한다.

## 2. 문제 정의 (Problem Statement)

보상형 광고 시청 결과를 어떤 유료 기능에 소비할지 서버가 어떻게 구분할 것인가?

## 3. 결정 동인 (Decision Drivers)

- 유료 기능이 계속 늘어난다
- AdMob 콘솔의 콜백 URL 등록은 수동이다

## 4. 검토한 대안 (Considered Options)

### 대안 1 — 기능별 별도 콜백 URL

- 출처: #315
- 장점: 기능별로 검증 로직이 분리된다
- 단점: 기능마다 콘솔 설정이 필요하다
- 비용·위험: 설정 누락 시 보상이 유실된다

### 대안 2 — custom_data 의 purchase_type 하나로 분기

- 출처: #315
- 장점: 콜백 URL 이 하나로 유지된다
- 단점: purchase_type 검증이 서버 한곳에 모인다
- 비용·위험: 잘못된 purchase_type 이 오면 거부해야 한다

## 5. 결정 (Decision)

custom_data 의 purchase_type 하나로 분기 을 택한다.

콘솔 설정을 늘리지 않고 기능을 추가할 수 있기 때문이다.

## 6. 결과 (Consequences)

### 긍정

- 새 유료 기능 추가 비용이 낮다

### 부정

- purchase_type 검증 누락이 전체 기능에 영향을 준다

### 후속 작업

- 새 유료 기능은 purchase_type 값과 Flyway 마이그레이션만 추가한다

## 7. 위험과 완화 (Risks & Mitigations)

| 위험 | 가능성 | 영향 | 완화 |
|---|---|---|---|
| 알 수 없는 purchase_type | 중간 | 중간 | 서명 검증 후 enum 매핑 실패 시 거부 |

## 8. 이행 및 검증 (Implementation & Validation)

- 이행: app-service 의 ad 도메인
- 검증: purchase_type 별 UseCase 테스트
- 재논의 조건: 유료 기능이 10종을 넘거나 기능별 검증 규칙이 달라질 때

## 9. 관련 결정 (Related Decisions)

- 없음

## 10. 변경 이력 (Revision History)

| 날짜 | 상태 | 변경 | 작성자 |
|---|---|---|---|
| 2026-10-03 | Proposed | 최초 작성 | NCSUAL |
