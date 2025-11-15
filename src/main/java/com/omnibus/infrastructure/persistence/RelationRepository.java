package com.omnibus.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.omnibus.domain.relation.Relation;
import com.omnibus.infrastructure.persistence.custom.RelationRepositoryQueryDsl;

public interface RelationRepository extends JpaRepository<Relation, UUID>, RelationRepositoryQueryDsl{
    Optional<Relation> findByUserIdAndRelationUserId(UUID userId, UUID RelationUserId);
}
