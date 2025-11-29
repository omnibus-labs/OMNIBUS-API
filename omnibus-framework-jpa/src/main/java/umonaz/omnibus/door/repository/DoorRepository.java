package umonaz.omnibus.door.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import umonaz.omnibus.door.query.DoorRepositoryQueryDsl;
import umonaz.omnibus.door.rdb.entity.Door;

public interface DoorRepository extends JpaRepository<Door, UUID>, DoorRepositoryQueryDsl{

    Boolean existsByUserId(final UUID id);
    
    @EntityGraph(attributePaths = {
        "user", "currentDoorDecoration",
        "currentDoorDecoration.signs"
    })
    @Override
    Optional<Door> findById(UUID id);

    @EntityGraph(attributePaths = {"user", "currentDoorDecoration", "currentDoorDecoration.signs"})
    Optional<Door> findByUserId(final UUID userId);
    
} 