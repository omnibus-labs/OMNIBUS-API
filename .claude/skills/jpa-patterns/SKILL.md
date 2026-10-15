---
name: jpa-patterns
description: Use when writing or reviewing omnibus-api JPA entities, QueryDSL queries, Adapter/Repository code, N+1 risks, or transaction scope — "N+1", "쿼리 최적화", "엔티티 설계".
---

# jpa-patterns

## 언제 사용하나
JPA 쿼리, N+1 문제, QueryDSL 작성, 엔티티 관계 설정에 대한 질문이 나올 때 적용한다.

## N+1 방지 전략

### @BatchSize — 컬렉션 지연 로딩 최적화
```java
@OneToMany(mappedBy = "door", fetch = FetchType.LAZY)
@BatchSize(size = 100)
private List<PostIt> postIts = new ArrayList<>();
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

### @QueryHints — 읽기 전용 성능 최적화
```java
@QueryHints(value = @QueryHint(name = HINT_FETCH_SIZE, value = "100"))
@QueryHints(value = @QueryHint(name = "org.hibernate.readOnly", value = "true"))
List<Door> findAllReadOnly();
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

## 페이지네이션 패턴

### Offset 기반 (기본, 소규모 데이터)
```java
// count 쿼리 분리 — fetchResults() 는 deprecated
public Page<DoorSummaryDto> findPage(Pageable pageable) {
    List<DoorSummaryDto> content = queryFactory
        .select(Projections.constructor(DoorSummaryDto.class, door.id, door.name))
        .from(door)
        .where(door.deletedAt.isNull())
        .offset(pageable.getOffset())
        .limit(pageable.getPageSize())
        .fetch();

    long total = queryFactory
        .select(door.count())
        .from(door)
        .where(door.deletedAt.isNull())
        .fetchOne();

    return new PageImpl<>(content, pageable, total);
}
```

### Cursor 기반 (대용량 데이터, 무한 스크롤)
```java
// createdAt + id 복합 커서 — 정렬 안정성 보장
public Slice<DoorSummaryDto> findSlice(UUID lastId, LocalDateTime lastCreatedAt, int size) {
    BooleanExpression cursor = lastId == null ? null :
        door.createdAt.lt(lastCreatedAt)
            .or(door.createdAt.eq(lastCreatedAt).and(door.id.lt(lastId)));

    List<DoorSummaryDto> content = queryFactory
        .select(Projections.constructor(DoorSummaryDto.class, door.id, door.name, door.createdAt))
        .from(door)
        .where(door.deletedAt.isNull(), cursor)
        .orderBy(door.createdAt.desc(), door.id.desc())
        .limit(size + 1L)  // hasNext 판단용
        .fetch();

    boolean hasNext = content.size() > size;
    return new SliceImpl<>(hasNext ? content.subList(0, size) : content,
                           PageRequest.of(0, size), hasNext);
}
```

## 트랜잭션 범위 규칙

- `@Transactional(readOnly = true)` — 조회 전용 UseCase 메서드
- 쓰기 메서드는 `@Transactional` (readOnly 제거)
- Facade 는 트랜잭션 없음 — 여러 UseCase 트랜잭션을 조율. Repository 는 Adapter 안에서만 호출
- 변경 감지(dirty checking)는 `@Transactional` 메서드 내에서만 동작

## 소프트 삭제 패턴

```java
// Entity
@Column(name = "deleted_at")
private LocalDateTime deletedAt;

public boolean isDeleted() { return deletedAt != null; }
public void delete() { this.deletedAt = LocalDateTime.now(); }

// Repository — 삭제되지 않은 데이터만 조회
default Optional<Door> findActiveById(UUID id) {
    return findById(id).filter(d -> !d.isDeleted());
}
```

## 체크리스트

- [ ] OneToMany 컬렉션에 `@BatchSize` 또는 `@EntityGraph` 적용
- [ ] 수정 쿼리는 `@Transactional` 메서드 내에서 변경 감지(dirty checking) 활용
- [ ] QueryDSL 조회 시 필요한 컬럼만 Projection 으로 가져오기
- [ ] 페이지네이션 시 `count` 쿼리 분리 (`fetchResults()` deprecated — 사용 금지)
- [ ] 대용량 목록 API에 cursor 기반 페이지네이션 적용 고려
- [ ] `findById` 실패 시 `BusinessException` throw (null 반환 금지)
- [ ] 읽기 전용 조회에 `@QueryHint(readOnly = true)` 적용 고려
- [ ] 엔티티 필드를 바꿨다면 `domain-rdb` 의 Flyway `db/migration/V{yyyy.MM.dd}__*.sql` 을 함께 추가 (`ddl-auto` 는 `validate` 유지)
