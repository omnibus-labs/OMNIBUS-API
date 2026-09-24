# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Build JAR
./gradlew clean build

# Run locally (API on port 8808, MySQL 3306, Redis 6379, MinIO 8091/8092)
docker compose up -d
```

Each `service/*` module that owns a deployment is its own executable (Team4-BF2 style): the monolith is `service/app-service` (`./gradlew :service:app-service:bootJar` → `omnibus.jar`) and the NICE account app is `service/account-service-webflux` (`omnibus-account.jar`). The root project holds shared build config only. The Docker Compose stack also runs an `omnibus-seed.jar` (`bootstrap/seed-launcher`) to seed the database.

## Module Architecture

Multi-module Gradle project. Dependency direction: `service → data`, `service → core:core-web → data`, everything → `core:common-core`.
Modules are named by the technology they run on (`-rdb`, `-redis`, `-webflux`). Packages did not move with the modules.

```
service/             One module per deployment; the module holds its controllers, facades, use cases AND its main class
  app-service          Monolith (omnibus.jar): OmnibusApplication, Spring Security / Redis session config,
                       REST API, NICE login, NICE account (servlet)
  account-service-webflux  NICE account app on the reactive stack (omnibus-account.jar)
  common-service       @UseCase / @Validator, ObjectMapper config (library)
data/                Domain models, exceptions, ports AND their storage adapters
  data-rdb             MySQL/JPA entities, repositories, Flyway migrations (former api-domain + data-jpa)
  data-redis           Redis adapters + blocking NICE account ports (former data-redis-blocking + account-domain-blocking)
  data-redis-reactive  Reactive Redis adapters + reactive NICE account ports
  data-auth-core       Auth tokens / NICE auth domain (former auth-domain)
  data-account-core    NICE account shared model (former account-domain-core)
  data-common          @Loader / @Saver / @Updater / @Deleter
core/
  common-core          ApiEntity, ErrorCode, BusinessException, utils
  core-web             Shared web support: validators (@ValidUUID), GlobalExceptionAdvice, LoggingFilter,
                       @LoginToken / @LoginUser resolvers + WebConfig (former api-core + auth-core)
bootstrap/           seed-launcher (standalone data seeding app)
client/              HTTP, S3 (MinIO), NICE, Kakao, AdMob, FCM clients
event/               Event publishing
worker/              Async task processing
test-support/        Shared test fixtures
```

## Request Lifecycle

```
Controller → Facade (@Component) → Service (@Transactional) → Repository → DB
                                                                          ↓
                                                                     ApiEntity<T>
```

- **Controllers** implement a `{Feature}ControllerSwagger` interface for Springdoc annotations
- **Facades** orchestrate multiple services; **Services** own transactions and DB access
- **Responses** are always wrapped: `ApiEntity.ok(data)` / `ApiEntity.fail(ErrorDto)`

## Conventions

**Naming by feature** (`umonaz.omnibus.{feature}`):
- `{Feature}Controller`, `{Feature}Facade`, `{Feature}Service`, `{Feature}Repository`
- Request DTOs: `{Feature}Request` / `{Feature}PatchRequest`
- Response DTOs: always have a static `of()` factory converting from domain model

**Exceptions**:
- All business exceptions extend `BusinessException(ErrorCode)` from `common-core`
- `ErrorCode` is an interface: `code()`, `message()`, `httpStatus()`
- One exception class per error variant, placed in the owning `data/` module (usually `data-rdb`)

**Domain entities**:
- UUID primary keys via `@GeneratedValue(strategy = GenerationType.UUID)`
- Extend `BasicTime` for `createdAt`/`modifiedAt`
- `@Builder(toBuilder = true)` + `@EqualsAndHashCode(of = "id", callSuper = false)`
- Bidirectional relationships wired through `setRelationShip()` builder methods
- Use `@BatchSize` on collections to prevent N+1; `@EntityGraph` on repository methods

**Validation**:
- `@Validated` at controller class level; `@Valid` on request body parameters
- Custom validators: `@ValidUUID`, `@ExistDoorDecoration`, `@ExistInterior`, `@ExistTimeLines`
- Validation groups via `CrudGroup` (Create / Update / Delete)

## Key Files

| Purpose | Path |
|---|---|
| Application entry | `service/app-service/src/main/java/umonaz/omnibus/OmnibusApplication.java` |
| App config | `service/app-service/src/main/resources/application.yml` (git-ignored) |
| Shared response | `core/common-core/…/response/ApiEntity.java` |
| Base exception | `core/common-core/…/exception/BusinessException.java` |

## Stack

- Spring Boot 3.5.13 / Java 21
- MySQL 8, Redis 6.2 (session + cache), MinIO (S3-compatible)
- QueryDSL 5.1.0 (Jakarta), MapStruct 1.6.3, Lombok
- SpringDoc OpenAPI 2.8.3 — Swagger UI at `/swagger`
- JPA: `open-in-view: false`

## Available Skills

| Skill | 용도 |
|---|---|
| `git-commit` | 컨벤셔널 커밋 메시지 생성 |
| `pr-review` | PR 생성, 본문 작성, 코드 리뷰 기준 |
| `java-code-review` | Java 21 코드 리뷰 |
| `spring-boot-patterns` | 계층 구조 패턴 검토 |
| `jpa-patterns` | JPA/QueryDSL 최적화 검토 |
| `exception-handling` | 예외 처리 패턴 검토 |
| `api-design` | REST API 설계 검토 |
| `test-quality` | 테스트 품질 검토 |
| `architecture-review` | 멀티 모듈 아키텍처 검토 |
