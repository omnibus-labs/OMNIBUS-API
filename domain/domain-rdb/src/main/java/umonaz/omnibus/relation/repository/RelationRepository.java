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
