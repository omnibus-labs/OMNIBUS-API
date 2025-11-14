package com.omnibus.infrastructure.persistence;

import java.util.Collection;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.secrets.Secrets;

public interface SecretsRepository extends JpaRepository<Secrets, UUID>{

    Integer countByIdIn(Collection<UUID> id);
}
