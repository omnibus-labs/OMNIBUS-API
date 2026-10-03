---
name: spring-boot-patterns
description: Use when writing or reviewing omnibus-api Controller, Facade, UseCase, Validator, Port, or Adapter code, or when unsure which layer a piece of logic belongs to — "레이어 구조", "어느 계층에 넣어야 해?", "UseCase 어떻게 만들어".
---

# spring-boot-patterns — 계층별 규칙

모듈 · 패키지 좌표와 OOD 판정은 `architecture-review` 가 맡는다. 여기서는 각 계층 **안의** 코드 규칙만 다룬다.

## 흐름
```
Controller ─▶ {Feature}Service (포트) ◀─ Facade ─▶ port.in.*Service ◀─ UseCase ─▶ port.out.*Loader/Saver ◀─ Adapter ─▶ Repository
app-service      data-rdb                app-service   data-rdb                 app-service   data-rdb                    data-rdb
```

## Controller — `api/{feature}/controller`
- `@RestController` + `@Validated`, `{Feature}ControllerSwagger` 구현 (Swagger 어노테이션은 `api/{feature}/swagger` 인터페이스에만)
- `{Feature}Service` 포트에만 의존, 비즈니스 분기 없음
- Request → Command 변환, 응답은 `ApiEntity.ok(...)`. 로그인 사용자는 `@LoginToken` / `@LoginUser`

## Facade — `{feature}/facade`, `@Component`
- `{Feature}Service` 를 구현해 여러 `port.in` 을 조율. **트랜잭션 없음**
- 다른 도메인이 필요하면 그 도메인의 `port.in` (예: `GetUserService`) 을 주입

```java
@Component
@RequiredArgsConstructor
public class PostItFacade implements PostItService {
    private final RegisterPostItService registerPostItService;
    private final GetUserService getUserService;
}
```

## UseCase — `{feature}/usecase`, `@UseCase`
- 이름 `{Action}{Feature}UseCase`, `port.in.{Action}{Feature}Service` 하나만 구현 (메서드 1~2개)
- `@Transactional` 은 여기서만 (조회는 `readOnly = true`)
- `port.out` 인터페이스에만 의존 — `Repository` · `JPAQueryFactory` 직접 주입 금지
- 실패는 `BusinessException` 하위 예외를 throw

```java
@UseCase
@RequiredArgsConstructor
public class GetPostItUseCase implements GetPostItService {
    private final PostItLoader postitLoader;

    @Override
    @Transactional(readOnly = true)
    public PostIt execute(final UUID postItId, final UUID viewerUserId) {
        return postitLoader.loadVisibleById(postItId, viewerUserId);
    }
}
```

## Validator — `{feature}/validator`, `@Validator`
- 여러 UseCase 가 공유하는 비즈니스 규칙 (소유·공개 범위·한도). 새 규칙은 UseCase 수정 대신 Validator 추가

## Port · Adapter — `data-rdb` `{feature}/port`, `{feature}/adapter`
- `port.out` 은 `{Feature}Loader` / `Saver` / `Updater` / `Deleter` 로 역할을 나눈다
- Adapter 는 `{Feature}Jpa{Role}` + `@Loader` 등. Repository 호출과 쿼리는 여기까지만

## DTO
- Request: `api/{feature}/request`, record + Jakarta validation
- Response: `api/{feature}/response`, 항상 `static of(...)` 팩터리

## 금지
| 위반 | 고칠 곳 |
|---|---|
| Controller → UseCase 직접 호출 | `{Feature}Service` 포트를 거친다 |
| Facade 에 `@Transactional` | UseCase 로 이동 |
| UseCase → 다른 도메인 UseCase · Adapter | Facade 에서 `port.in` 으로 조율 |
| Entity 를 응답으로 반환 | Response `of()` 로 변환 |
