package umonaz.omnibus.relation.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.relation.domain.model.Relation;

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

    @EntityGraph(attributePaths = {"relationUser"})
    Optional<Relation> findByIdAndRelationUserId(UUID relationId, UUID relationUserId);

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
    @Query("DELETE FROM Relation r WHERE r.relationUser.id = :targetUserId")
    void deleteAllByRelationUserId(UUID targetUserId);
}
