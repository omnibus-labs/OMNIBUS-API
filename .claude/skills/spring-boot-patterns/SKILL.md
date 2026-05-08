# spring-boot-patterns

## 언제 사용하나
새 기능을 추가하거나, 계층 구조 검토가 필요할 때 적용한다.
"레이어 구조", "패턴 맞아?", "어느 계층에 넣어야 해?" 키워드에 반응한다.

## 이 프로젝트의 계층 구조

```
[omnibus-api]       Controller          — HTTP 요청/응답, 검증
[omnibus-service]   Facade              — 유스케이스 조율, 여러 Service 호출
[omnibus-service]   Service             — 단일 도메인 트랜잭션, DB 접근
[omnibus-domain]    Domain Model        — 엔티티, 값 객체, 예외, ErrorCode
[omnibus-data]      Repository          — JPA / QueryDSL / Redis
```

## 각 계층의 규칙

### Controller (`omnibus-api`)
- `@RestController` + `@RequiredArgsConstructor`
- `{Feature}ControllerSwagger` 인터페이스 구현 (Springdoc 분리)
- `@Validated` 클래스 레벨, `@Valid` 파라미터 레벨
- UUID path variable에는 반드시 `@ValidUUID`
- 비즈니스 로직 없음 — Facade 위임만

```java
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/door")
public class DoorController implements DoorControllerSwagger {
    private final DoorFacade doorFacade;

    @GetMapping("/{id}")
    public ApiEntity<DoorResponse> find(@PathVariable @ValidUUID String id) {
        return ApiEntity.ok(doorFacade.find(id));
    }
}
```

### Facade (`omnibus-service`, `@Component`)
- 트랜잭션 없음 (Service 에 위임)
- 여러 Service / Client 를 조율하는 유스케이스 진입점
- Response 객체 변환은 Facade 에서 수행

```java
@Component
@RequiredArgsConstructor
public class DoorFacade {
    private final DoorService doorService;

    public DoorResponse find(String id) {
        Door door = doorService.findById(id);
        return DoorResponse.of(door);
    }
}
```

### Service (`omnibus-service`, `@Service`)
- `@Transactional` (읽기 전용이면 `readOnly = true`)
- 단일 도메인 책임 — 다른 도메인의 Service 를 직접 호출하지 않음
- 존재하지 않는 엔티티 접근 시 `BusinessException` throw

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoorService {
    private final DoorRepository doorRepository;

    public Door findById(String id) {
        return doorRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new DoorNotFoundException(DoorErrorCode.DOOR_NOT_FOUND));
    }
}
```

### Repository (`omnibus-data`)
- `JpaRepository<Entity, UUID>` 상속
- 복잡한 조회는 QueryDSL `JPAQueryFactory` 사용
- `@EntityGraph` 로 연관 엔티티 즉시 로딩 (N+1 방지)

### Domain Model (`omnibus-domain`)
- `BasicTime` 상속
- `@Builder(toBuilder = true)` + `@EqualsAndHashCode(of = "id", callSuper = false)`
- 양방향 관계는 `setRelationShip()` 메서드로 설정

## 계층 위반 패턴 (금지)

| 위반 | 설명 |
|---|---|
| Controller → Service 직접 호출 | Facade 를 거쳐야 함 |
| Service → 다른 도메인 Service 호출 | Facade 에서 조율 |
| Facade에 `@Transactional` | 트랜잭션은 Service 책임 |
| Controller에 비즈니스 로직 | 검증/매핑만 허용 |
| Repository에 비즈니스 규칙 | 순수 데이터 접근만 |

## Request / Response DTO

```java
// Request — record 또는 bean, Jakarta validation 사용
public record DoorCreateRequest(
    @NotBlank String name,
    @NotNull @Min(1) Integer capacity
) {}

// Response — 항상 static of() 팩터리
public record DoorResponse(String id, String name) {
    public static DoorResponse of(Door door) {
        return new DoorResponse(door.getId().toString(), door.getName());
    }
}
```
