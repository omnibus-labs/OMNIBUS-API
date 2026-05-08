# architecture-review

## 언제 사용하나
새 모듈 추가, 의존성 방향 검토, 패키지 구조 설계 질문 시 적용한다.
"아키텍처 맞아?", "모듈 어디 넣어야 해?", "의존성 방향" 키워드에 반응한다.

## 의존성 방향 규칙

```
omnibus-api  →  omnibus-service  →  omnibus-domain
                      ↓
                omnibus-data  →  omnibus-domain
                      ↓
                omnibus-core
```

- `api` → `service` → `domain` ← `data` ← `service`
- `core` 는 모든 모듈이 의존 (반대 방향 금지)
- `domain` 은 Spring, JPA 등 프레임워크에 의존하지 않는 것이 이상적
- 순환 의존성 절대 금지

## 새 도메인 추가 체크리스트

새 도메인 `{feature}` 을 추가할 때 생성해야 하는 파일:

```
omnibus-domain/api-domain
  └── umonaz/omnibus/{feature}/domain/model/{Feature}.java         — 엔티티
  └── umonaz/omnibus/{feature}/domain/exception/{Feature}*Exception.java
  └── umonaz/omnibus/{feature}/domain/exception/{Feature}ErrorCode.java

omnibus-data/data-jpa
  └── umonaz/omnibus/{feature}/repository/{Feature}Repository.java

omnibus-service/api-service
  └── umonaz/omnibus/{feature}/{Feature}Service.java
  └── umonaz/omnibus/{feature}/facade/{Feature}Facade.java

omnibus-api/app-api
  └── umonaz/omnibus/api/{feature}/controller/{Feature}Controller.java
  └── umonaz/omnibus/api/{feature}/controller/{Feature}ControllerSwagger.java
  └── umonaz/omnibus/api/{feature}/dto/{Feature}Request.java
  └── umonaz/omnibus/api/{feature}/dto/{Feature}Response.java
```

## 패키지 구조 원칙

- 계층별이 아닌 **도메인별** 패키지 구조: `umonaz.omnibus.{feature}.*`
- 같은 도메인의 클래스끼리 같은 패키지 (단, 모듈로 분리)
- 내부 구현 클래스는 `package-private` 으로 노출 최소화

## 모듈별 책임 위반 감지

| 위반 패턴 | 설명 |
|---|---|
| `omnibus-api` 에 `@Entity` | 도메인 모듈로 이동 |
| `omnibus-service` 에 `@RestController` | API 모듈로 이동 |
| `omnibus-domain` 에 `@Repository` | Data 모듈로 이동 |
| `omnibus-data` 에서 `omnibus-api` 클래스 import | 의존성 역전 |
| `omnibus-domain` 에서 Spring 어노테이션 import | 도메인 오염 |

## 외부 클라이언트 위치

HTTP, S3, NICE 같은 외부 시스템 클라이언트는 `omnibus-api-client` 에 위치.
- Service 에서 직접 호출 (Facade 에서 Client + Service 를 조율)
- 클라이언트 인터페이스 추상화로 테스트 가능성 확보

## 이벤트 & 비동기 작업

- 도메인 이벤트 발행: `omnibus-event`
- 비동기 처리 (배치, 스케줄): `omnibus-worker`
- Service 에서 직접 처리하지 않고 이벤트로 분리하면 트랜잭션 경계 명확해짐
