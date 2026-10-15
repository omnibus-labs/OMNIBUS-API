---
name: architecture-review
description: Use when deciding where omnibus-api code belongs, adding a feature or module, reviewing dependency direction, or judging a design with OOD principles (SRP, OCP, DIP, cohesion, coupling, encapsulation) — "어디에 둬야 해?", "구조 맞아?", "OOD 관점으로 봐줘".
---

# architecture-review — OOD 판단

## 입력 · 출력
- **입력**: 판단 대상 (클래스·패키지·모듈·diff·설계안)
- **출력**: 차원 좌표, 원칙별 판정 (`OK` / `위반` / `해당 없음`), 위반마다 근거 위치와 고칠 방향
- **하지 않음**: 코드 수정. 계층별 세부 규칙은 아래 SKILL 에 맡긴다.

## 1. 좌표 정하기 — 4차원
모든 클래스의 위치는 네 좌표로 정해지며, 패키지는 모듈을 따라 움직이지 않는다.
- **D1 배포**: `service/*` 모듈 하나 = 배포 하나 (main 클래스 포함). app-service → `omnibus.jar`, account-service-webflux → `omnibus-account.jar`, seed-service → `omnibus-seed.jar`
- **D2 저장 기술**: `domain-rdb` · `domain-redis` · `domain-redis-reactive` · `domain-*-core`. 모듈 이름 = 저장 기술, 포트와 어댑터가 함께 산다
- **D3 계층**: Controller → Facade → UseCase → Port → Adapter → Repository, 바깥 → 안쪽 한 방향
- **D4 도메인**: 같은 feature 는 모듈이 달라도 `umonaz.omnibus.{feature}` 패키지

의존은 `service → core:core-web → domain`, `service → domain`, 전부 → `core:common-core`. 역방향 · 순환 금지.
대상마다 `(D1, D2, D3, D4)` 을 적는다. 좌표가 둘 이상 나오면 그 자체가 SRP 위반 신호다.

| 계층 D3 | 모듈 | 패키지 |
|---|---|---|
| Controller · Request · Response · Swagger | `service/app-service` | `umonaz.omnibus.{feature}` (Controller · Swagger) / `{feature}.dto` (Request · Response) |
| Facade (`{Feature}Service` 구현) | `service/app-service` | `umonaz.omnibus.{feature}.facade` |
| UseCase · Validator | `service/app-service` | `umonaz.omnibus.{feature}.usecase` / `validator` |
| Port in/out · `{Feature}Service` 계약 | `domain/domain-rdb` (Redis 면 `domain-redis`) | `umonaz.omnibus.{feature}.port.in` / `port.out` / `service` |
| Adapter (`@Loader` · `@Saver` · `@Updater` · `@Deleter`) · Repository | `domain/domain-rdb` | `umonaz.omnibus.{feature}.adapter` / `repository` |
| Entity · VO · Command · Exception | `domain/domain-rdb` | `umonaz.omnibus.{feature}.domain.*` / `exception` |
| 외부 연동 | `client/{nice,kakao,fcm,admob,s3,http}-client` | — |
| 비동기 | `event/*` 발행 → `worker/*` 처리 | — |

## 2. 원칙별 판정 (이 코드베이스 기준)

| 원칙 | 이렇게 보면 OK | 위반 신호 |
|---|---|---|
| SRP | UseCase 하나 = 유스케이스 하나 (`Get` / `Register` / `Edit` / `Delete`) | 한 UseCase 가 여러 동작, Controller 에 비즈니스 분기 |
| OCP | 새 규칙은 Validator · 새 UseCase · 새 Adapter 를 추가해 확장 | 기존 UseCase 에 `if (type == …)` 가지를 계속 추가 |
| DIP | UseCase 는 `port.out` 인터페이스에만 의존 | UseCase 가 `*Repository` 나 `JPAQueryFactory` 를 직접 주입 |
| Cohesion | 같은 feature 클래스가 같은 `{feature}` 패키지 | feature 로직이 `global` · `common` 으로 새어 나감 |
| Coupling | 다른 도메인은 Facade 에서 그 도메인의 `port.in` 으로 조율 | UseCase 가 다른 도메인의 UseCase · Adapter 를 직접 호출 |
| Encapsulation | Controller 는 Request → Command, Facade 는 Entity → Response 변환 | Entity 가 응답으로 노출, setter 로 상태 변경 |
| 의존 방향 | `service → core-web → domain`, 전부 → `common-core` | `domain` 이 `service` 를 import, 순환 |

원칙을 기계적으로 적용하지 않는다. 클래스가 하나뿐이고 변경 이유도 하나면 인터페이스 추출을 요구하지 않는다.

## 3. 세부 규칙 위임
| 판정 중 필요한 것 | SKILL |
|---|---|
| 계층별 코드 규칙 (Controller ~ Adapter) | `spring-boot-patterns` |
| 엔티티 · 쿼리 · 트랜잭션 | `jpa-patterns` |
| ErrorCode · 예외 배치 | `exception-handling` |

## 4. 위임 (컨텍스트 ≥ 200k)
모듈 전체 스캔은 `Explore` 서브에이전트에 맡긴다. 프롬프트는 "대상 feature 의 클래스를 위 표의 좌표로 분류하고, DIP 와 Coupling 위반 후보를 파일:라인으로 반환" 으로 준다. 메인은 반환된 후보만 판정한다.

## 출력 형식
```
## 좌표
- PostItFacade → (app-service, -, Facade, postit)

## 판정
| 원칙 | 판정 | 근거 |
|---|---|---|
| DIP | 위반 | RegisterPostItUseCase.java:23 — PostItRepository 직접 주입 → PostItSaver 포트로 |

## 새 feature 추가 시 생성 목록 (해당할 때만)
```
