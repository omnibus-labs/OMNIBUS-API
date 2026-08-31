package umonaz.omnibus.postit.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.door.domain.projection.DoorPosition;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItRepository extends JpaRepository<PostIt, UUID> {

    @Override
    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public Optional<PostIt> findById(final UUID postItId);

    /**
     * 조회자에게 보이는 포스트잇 단건 조회.
     *
     * <p>「문 주인에게만 공개」(visibleToPublic=false)인 포스트잇은 문 주인과 작성자에게만 보인다.
     *
     * <p>권한이 없으면 빈 값을 돌려주어 호출부가 "없음"과 동일하게 처리하도록 한다.
     * (별도 403 을 주면 해당 위치에 비공개 포스트잇이 존재한다는 사실 자체가 드러난다.)
     *
     * <p>문 주인 판별에 postIt.ownerDoor.user 경로를 쓰지 않는다. Door.user 는 역방향(mappedBy)이라
     * 해당 경로가 암묵적 INNER JOIN 을 만들고, 문에 연결된 사용자가 없으면 전체 공개 포스트잇까지 결과에서 사라진다.
     * FK(users.door_id)를 직접 보는 EXISTS 로 조회 대상 자체는 줄어들지 않게 한다.
     */
    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    @Query(
            """
        select postIt
        from PostIt postIt
        where postIt.id = :postItId
          and (postIt.visibleToPublic = true
                or postIt.authorUser.id = :viewerUserId
                or exists (select 1 from Users doorOwner
                            where doorOwner.door.id = postIt.ownerDoor.id
                              and doorOwner.id = :viewerUserId))
        """)
    public Optional<PostIt> findVisibleById(final UUID postItId, final UUID viewerUserId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public List<PostIt> findByOwnerDoor_Id(final UUID doorId);

    /**
     * 조회자에게 보이는 특정 문의 포스트잇 목록 조회.
     *
     * <p>「문 주인에게만 공개」인 포스트잇은 문 주인과 작성자에게만 포함된다.
     */
    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    @Query(
            """
        select postIt
        from PostIt postIt
        where postIt.ownerDoor.id = :doorId
          and (postIt.visibleToPublic = true
                or postIt.authorUser.id = :viewerUserId
                or exists (select 1 from Users doorOwner
                            where doorOwner.door.id = postIt.ownerDoor.id
                              and doorOwner.id = :viewerUserId))
        """)
    public List<PostIt> findVisibleByOwnerDoorId(final UUID doorId, final UUID viewerUserId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public Optional<PostIt> findByIdAndOwnerDoor_Id(final UUID postitId, final UUID doorId);

    /**
     * 작성자가 쓴 포스트잇 일괄 삭제(계정 탈퇴 경로).
     *
     * <p>벌크 JPQL 이 아니라 파생 삭제 쿼리다. 엔티티를 읽어 하나씩 em.remove() 로 지워야
     * {@code @ElementCollection} 인 postit_hidden_range 자식 행이 함께 정리된다.
     * 벌크 삭제는 자식 행을 남겨 FK 제약(MySQL 1451)에 걸린다.
     *
     * <p>대상을 메모리로 읽는 대신 정확성을 택했다. 한 사람이 쓴 포스트잇 수는 탈퇴 1 회에
     * 한 번 읽을 만한 규모다.
     */
    void deleteAllByAuthorUser_Id(final UUID authorUserId);

    /**
     * 삭제 권한이 있는 사용자 기준 단건 조회.
     *
     * <p>문 주인(자기 문에 붙은 남의 포스트잇 포함)과 작성자(남의 문에 붙인 자기 포스트잇)만 대상이 된다.
     * 권한이 없으면 빈 값을 돌려주어 호출부가 "없음"과 동일하게 처리한다(postIt-001).
     * 별도 403 을 주면 그 ID 의 포스트잇이 존재한다는 사실 자체가 드러난다.
     *
     * <p>status 는 걸지 않는다. 보관함(ARCHIVED)에서도 같은 삭제를 쓴다.
     *
     * <p>문 주인 판별에 postIt.ownerDoor.user 경로를 쓰지 않는 이유는 {@link #findVisibleById} 와 같다.
     * 역방향(mappedBy) 경로가 암묵적 INNER JOIN 을 만들어 문에 연결된 사용자가 없으면 결과가 통째로 사라진다.
     */
    @EntityGraph(attributePaths = {"hiddenRanges"})
    @Query(
            """
        select postIt
        from PostIt postIt
        where postIt.id = :postItId
          and (postIt.authorUser.id = :requesterUserId
                or exists (select 1 from Users doorOwner
                            where doorOwner.door.id = postIt.ownerDoor.id
                              and doorOwner.id = :requesterUserId))
        """)
    public Optional<PostIt> findDeletableById(final UUID postItId, final UUID requesterUserId);

    /**
     * 수정 권한이 있는 사용자 기준 단건 조회.
     *
     * <p>권한 판정은 {@link #findDeletableById} 와 같다 — 문 주인이거나 작성자만 대상이고, 아니면 빈 값을
     * 돌려주어 호출부가 "없음"으로 끝낸다(postIt-001). 한쪽 규칙을 고치면 다른 쪽도 함께 봐야 한다.
     *
     * <p>그런데도 조회를 합치지 않은 것은 함께 읽어야 할 것이 다르기 때문이다. 삭제는 지우고 끝이라
     * 가림 구간만 있으면 되지만, 수정은 수정된 포스트잇을 그대로 응답으로 돌려주므로 작성자·프로필·문까지
     * 필요하다. 여기서 덜 읽으면 open-in-view 가 꺼진 상태에서 응답을 만들 때 세션이 이미 닫혀 있다.
     *
     * <p>status 는 걸지 않는다. 보관함(ARCHIVED)에 있는 포스트잇도 내용 수정 대상이다.
     */
    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    @Query(
            """
        select postIt
        from PostIt postIt
        where postIt.id = :postItId
          and (postIt.authorUser.id = :requesterUserId
                or exists (select 1 from Users doorOwner
                            where doorOwner.door.id = postIt.ownerDoor.id
                              and doorOwner.id = :requesterUserId))
        """)
    public Optional<PostIt> findEditableById(final UUID postItId, final UUID requesterUserId);

    /**
     * 여러 문에 붙어 있는 포스트잇의 좌표만 읽는다. 전단지 부착 배치의 겹침 회피용이다.
     *
     * <p>엔티티로 읽으면 {@code @EntityGraph} 가 붙은 다른 조회들처럼 본문·작성자·가림 범위까지 끌고 온다.
     * 배치는 문 하나마다 그것을 반복하므로 좌표만 뽑는다.
     *
     * <p>좌표가 없는 포스트잇(마이그레이션 이전 데이터)은 자리를 특정할 수 없어 뺀다.
     */
    @Query(
            """
        select new umonaz.omnibus.door.domain.projection.DoorPosition(
            postIt.ownerDoor.id, postIt.position.dx, postIt.position.dy)
        from PostIt postIt
        where postIt.ownerDoor.id in :doorIds
          and postIt.position.dx is not null
          and postIt.position.dy is not null
        """)
    public List<DoorPosition> findPositionsByDoorIds(final Collection<UUID> doorIds);
}
