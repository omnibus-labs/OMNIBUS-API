package umonaz.omnibus.relation.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.relation.domain.model.Relation;


public interface RelationRepository extends JpaRepository<Relation, UUID>{
    Optional<Relation> findByUserIdAndRelationUserId(UUID userId, UUID RelationUserId);
}
