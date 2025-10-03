package com.omnibus.infra.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.door.Door;
import com.omnibus.infra.repository.custom.DoorQueryDslRepository;

public interface DoorRepository extends JpaRepository<Door, UUID>, DoorQueryDslRepository{

    Boolean existsByUserId(final UUID id);
    
    @EntityGraph(attributePaths = {"user", "currentDoorDecoration", "currentDoorDecoration.signs"})
    @Override
    Optional<Door> findById(UUID id);

    @EntityGraph(attributePaths = {"user", "currentDoorDecoration", "currentDoorDecoration.signs"})
    Optional<Door> findByUserId(final UUID userId);
    
} 