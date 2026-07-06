# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Build JAR
./gradlew clean build

# Run locally (API on port 8808, MySQL 3306, Redis 6379, MinIO 8091/8092)
docker compose up -d
```

The main launcher is `omnibus-bootstrap/monolith-launcher`. The Docker Compose stack also runs an `omnibus-seed.jar` to seed the database.

## Module Architecture

Multi-module Gradle project. Dependency direction: `api → service → domain ← data ← service`.

```
omnibus-api/        REST controllers (app-api, auth-api, account-api)
omnibus-service/    Business logic facades & transactional services (api-service, auth-service, account-service)
omnibus-domain/     Domain models & exceptions (api-domain, auth-domain, account-domain)
omnibus-data/       Repositories (data-jpa, data-redis)
omnibus-core/       Shared utilities (common-core: ApiEntity, ErrorCode, BusinessException; api-core: validators)
omnibus-bootstrap/  Application launchers (monolith-launcher)
omnibus-api-client/ HTTP, S3 (MinIO), NICE auth clients
omnibus-event/      Event publishing
omnibus-worker/     Async task processing
omnibus-security/   Spring Security + Redis session config
omnibus-test-support/ Shared test fixtures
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
- One exception class per error variant, placed in `{domain}-domain`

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
| Application entry | `omnibus-bootstrap/monolith-launcher/…/OmnibusApplication.java` |
| App config | `omnibus-bootstrap/monolith-launcher/src/main/resources/application.yml` |
| Shared response | `omnibus-core/common-core/…/response/ApiEntity.java` |
| Base exception | `omnibus-core/common-core/…/exception/BusinessException.java` |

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
