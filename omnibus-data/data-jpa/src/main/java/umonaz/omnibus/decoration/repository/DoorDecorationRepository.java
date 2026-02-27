package umonaz.omnibus.decoration.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import umonaz.omnibus.decoration.domain.model.DoorDecoration;

public interface DoorDecorationRepository extends JpaRepository<DoorDecoration, UUID>{

    Boolean existsByIdIn(Collection<UUID> ids);

    @EntityGraph(attributePaths = {"image"})
    List<DoorDecoration> findByIdIn(Collection<UUID> ids);

    @Override
    @EntityGraph(attributePaths = {"image"})
    Optional<DoorDecoration> findById(UUID id);

    @Override
    @EntityGraph(attributePaths = {"image"})
    List<DoorDecoration> findAll();
} 
