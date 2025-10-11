package com.omnibus.infra.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.omnibus.domain.relation.Relation;

public interface RelationRepository extends JpaRepository<Relation, UUID>{

}
