package com.omnibus.infrastructure.persistence.door.decoration;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.door.decoration.DoorDecoration;

public interface DoorDecorationRepository extends JpaRepository<DoorDecoration, UUID>{

    Boolean existsByIdIn(Collection<UUID> ids);

    List<DoorDecoration> findByIdIn(Collection<UUID> ids);

} 
