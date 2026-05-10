# jpa-patterns

## 언제 사용하나
JPA 쿼리, N+1 문제, QueryDSL 작성, 엔티티 관계 설정에 대한 질문이 나올 때 적용한다.

## N+1 방지 전략

### @BatchSize — 컬렉션 지연 로딩 최적화
```java
@OneToMany(mappedBy = "door", fetch = FetchType.LAZY)
@BatchSize(size = 100)
private List<postIt> postIts = new ArrayList<>();
```

### @EntityGraph — 특정 쿼리에서 즉시 로딩
```java
@EntityGraph(attributePaths = {"decoration", "interior"})
Optional<Door> findWithDetailsById(UUID id);
```

### QueryDSL JOIN FETCH — 복잡한 조건 포함 로딩
```java
return queryFactory
    .selectFrom(door)
    .leftJoin(door.decoration, decoration).fetchJoin()
    .where(door.id.eq(id))
    .fetchOne();
```

## 엔티티 기본 구조

```java
@Entity
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "id", callSuper = false)
public class Door extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // 양방향 관계 설정 메서드
    public void setRelationShip(DoorDecoration decoration) {
        this.decoration = decoration;
        decoration.setDoor(this);
    }
}
```

## 양방향 관계 규칙

- 연관 설정은 반드시 `setRelationShip()` 메서드를 통해 처리
- `mappedBy` 쪽(non-owning)에서는 직접 필드 세팅 금지
- `CascadeType.ALL` + `orphanRemoval = true` 는 부모-자식 생명주기가 동일할 때만

```java
@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
@JoinColumn(name = "decoration_id")
private DoorDecoration decoration;
```

## QueryDSL 작성 패턴

```java
// Projection — 필요한 컬럼만 조회
public List<DoorSummaryDto> findSummaries() {
    return queryFactory
        .select(Projections.constructor(DoorSummaryDto.class,
            door.id, door.name, door.createdAt))
        .from(door)
        .where(door.deletedAt.isNull())
        .fetch();
}

// 동적 조건 — BooleanBuilder 사용
public List<Door> search(DoorSearchCondition cond) {
    BooleanBuilder builder = new BooleanBuilder();
    if (cond.name() != null) builder.and(door.name.contains(cond.name()));
    if (cond.ownerId() != null) builder.and(door.owner.id.eq(cond.ownerId()));
    return queryFactory.selectFrom(door).where(builder).fetch();
}
```

## 트랜잭션 범위 규칙

- `@Transactional(readOnly = true)` — 조회 전용 Service 메서드
- 쓰기 메서드는 `@Transactional` (readOnly 제거)
- Facade 는 트랜잭션 없음 — 여러 Service 트랜잭션을 조율

## 체크리스트

- [ ] OneToMany 컬렉션에 `@BatchSize` 또는 `@EntityGraph` 적용
- [ ] 수정 쿼리는 `@Transactional` 메서드 내에서 변경 감지(dirty checking) 활용
- [ ] QueryDSL 조회 시 필요한 컬럼만 Projection 으로 가져오기
- [ ] 페이지네이션 시 `count` 쿼리 분리 (`fetchResults()` 대신 별도 count)
- [ ] `findById` 실패 시 `BusinessException` throw (null 반환 금지)
