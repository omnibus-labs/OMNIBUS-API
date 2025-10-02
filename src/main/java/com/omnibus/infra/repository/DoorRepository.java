package com.omnibus.infra.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.omnibus.domain.door.Door;

public interface DoorRepository extends JpaRepository<Door, UUID>{

    Boolean existsByUserId(final UUID id);
    
    @EntityGraph(attributePaths = {"user", "currentDoorDecoration", "currentDoorDecoration.signs"})
    @Override
    Optional<Door> findById(UUID id);

    @EntityGraph(attributePaths = {"user", "currentDoorDecoration", "currentDoorDecoration.signs"})
    Optional<Door> findByUserId(final UUID userId);
    
    @Query(
        value = 
        """
            select d
            from Door d
            left join fetch d.user u
            left join fetch d.currentDoorDecoration cdd
            left join fetch cdd.paint p
            left join fetch cdd.handle h
            left join fetch cdd.signs s
            left join fetch s.sign si
            left join fetch p.image pi
            left join fetch h.image hi
            left join fetch si.image sii
            left join fetch si.asset sia     
        """,
        countQuery = 
        """
            select count(d)
            from Door d
        """
    )
    @Override
    Page<Door> findAll(Pageable pageable);

    @Query(
        value = 
        """
            select d
            from Door d
            left join fetch d.user u
            left join fetch d.currentDoorDecoration cdd
            left join fetch cdd.paint p
            left join fetch cdd.handle h
            left join fetch cdd.signs s
            left join fetch s.sign si
            left join fetch p.image pi
            left join fetch h.image hi
            left join fetch si.image sii
            left join fetch si.asset sia
            order by RAND()
        """,
        countQuery = 
        """
            select count(d)
            from Door d
        """
    )
    Page<Door> findAllRandomly(final Pageable pageable);
} 