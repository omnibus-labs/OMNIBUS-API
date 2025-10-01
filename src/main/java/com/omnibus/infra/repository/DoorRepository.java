package com.omnibus.infra.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.door.Door;

public interface DoorRepository extends JpaRepository<Door, UUID>{

    List<Door> findByIdIn(Collection<UUID> ids);
    
    Boolean existsByUserId(final UUID id);
} 