package com.omnibus.infra.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.omnibus.domain.relation.Relation;
import com.omnibus.infra.repository.custom.RelationRepositoryQueryDsl;

public interface RelationRepository extends JpaRepository<Relation, UUID>, RelationRepositoryQueryDsl{
    Optional<Relation> findByUserIdAndRelationUserId(UUID userId, UUID RelationUserId);
}
