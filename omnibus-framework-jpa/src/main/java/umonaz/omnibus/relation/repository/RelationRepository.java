package umonaz.omnibus.relation.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import umonaz.omnibus.relation.query.RelationRepositoryQueryDsl;
import umonaz.omnibus.relation.rdb.entity.Relation;


public interface RelationRepository extends JpaRepository<Relation, UUID>, RelationRepositoryQueryDsl{
    Optional<Relation> findByUserIdAndRelationUserId(UUID userId, UUID RelationUserId);
}
