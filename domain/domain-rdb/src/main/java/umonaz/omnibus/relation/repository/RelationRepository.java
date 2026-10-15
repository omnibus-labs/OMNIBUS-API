package umonaz.omnibus.relation.repository;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;

public interface RelationRepository extends JpaRepository<Relation, UUID> {
    @Query(
            value =
                    """
        select relation
        from Relation relation
        left join fetch relation.user
        left join fetch relation.relationUser
        where (relation.user.id = :userId and relation.relationUser.id = :relationUserId)
           or (relation.user.id = :relationUserId and relation.relationUser.id = :userId)
            """)
    List<Relation> findByUserIdAndRelationUserId(UUID userId, UUID relationUserId);

    @Query(
            value =
                    """
        select case when count(relation) > 0 then true else false end
        from Relation relation
        where relation.status = :status
          and ((relation.user.id = :userId and relation.relationUser.id = :relationUserId)
            or (relation.user.id = :relationUserId and relation.relationUser.id = :userId))
            """)
    boolean existsBetweenByStatus(Status status, UUID userId, UUID relationUserId);

    /**
     * 뷰어와 후보 사용자들 사이의 수락된 관계에서 상대방 id 만 골라 돌려준다.
     * 수락된 인연은 방향별 두 행으로 저장되므로 어느 쪽 행이 잡히든 상대방으로 정규화한다.
     *
     * <p>목록 화면이 문마다 존재 여부를 묻지 않도록 페이지 단위로 모아 조회한다. 후보 수가 페이지 크기로
     * 묶여 있어 IN 목록도 그만큼만 길어진다.
     */
    @Query(
            value =
                    """
        select case when relation.user.id = :userId then relation.relationUser.id else relation.user.id end
        from Relation relation
        where relation.status = :status
          and ((relation.user.id = :userId and relation.relationUser.id in :candidateUserIds)
            or (relation.relationUser.id = :userId and relation.user.id in :candidateUserIds))
            """)
    List<UUID> findAcceptedPartnerIdsIn(Status status, UUID userId, Collection<UUID> candidateUserIds);

    @EntityGraph(attributePaths = {"relationUser"})
    Optional<Relation> findByIdAndRelationUserId(UUID relationId, UUID relationUserId);

    /**
     * 관계의 어느 쪽 당사자로든 참여한 사용자에게 해당 행을 돌려준다.
     * 인연 끊기(established)와 받은 요청 거절(pending)이 같은 DELETE 를 쓰기 때문에 owner/target 을 가리지 않는다.
     */
    @Query(
            value =
                    """
        select relation
        from Relation relation
        join fetch relation.user
        join fetch relation.relationUser
        where relation.id = :relationId
          and (relation.user.id = :userId or relation.relationUser.id = :userId)
            """)
    Optional<Relation> findByIdAndParticipantId(UUID relationId, UUID userId);

    Optional<Relation> findByIdAndUserId(UUID relationId, UUID userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            value =
                    """
        delete from Relation relation
        where relation.id = :relationId
              and (
                  relation.user.id = :userId
                  or relation.relationUser.id = :userId
              )
        """)
    void deleteByIdAndUserId(UUID relationId, UUID userId);

    /**
     * 두 사용자 사이의 해당 상태 관계를 방향에 상관없이 모두 지우고, 지운 행 수를 반환한다.
     * 수락된 인연은 방향별 두 행으로 저장되므로 한 행만 지우면 상대방 목록에 그대로 남는다.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            value =
                    """
        delete from Relation relation
        where relation.status = :status
          and ((relation.user.id = :userId and relation.relationUser.id = :relationUserId)
            or (relation.user.id = :relationUserId and relation.relationUser.id = :userId))
        """)
    int deleteBetweenByStatus(Status status, UUID userId, UUID relationUserId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Relation r WHERE r.relationUser.id = :targetUserId")
    void deleteAllByRelationUserId(UUID targetUserId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            value =
                    """
        update Relation relation
        set relation.status = :expiredStatus,
            relation.updatedAt = :now
        where relation.status = :pendingStatus
              and relation.createdAt < :threshold
        """)
    int updateStatusToExpired(Status pendingStatus, Status expiredStatus, Timestamp threshold, Timestamp now);
}
