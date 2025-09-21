package com.omnibus.infra.repository;

import java.util.Collection;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.door_decoration.DoorDecoration;

public interface DoorDecorationRepository extends JpaRepository<DoorDecoration, UUID>{


    Boolean existsByIdIn(Collection<UUID> ids);
} 
