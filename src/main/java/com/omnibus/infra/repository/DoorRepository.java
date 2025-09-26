package com.omnibus.infra.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.door.Door;

public interface DoorRepository extends JpaRepository<Door, UUID>{

    Optional<Door> findByUserId(final UUID id);

    Boolean existsByUserId(final UUID id);
} 