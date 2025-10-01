package com.omnibus.infra.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.omnibus.domain.door.Door;

public interface DoorRepository extends JpaRepository<Door, UUID>{

    List<Door> findByIdIn(final Collection<UUID> ids);
    
    Boolean existsByUserId(final UUID id);

    @Query(
        value = 
        """
            SELECT d
            FROM Door d
            ORDER BY RAND()
        """,
        countQuery = 
        """
            SELECT count(d)
            FROM Door d
        """
    )
    Page<Door> findAllRandomly(final Pageable pageable);
} 