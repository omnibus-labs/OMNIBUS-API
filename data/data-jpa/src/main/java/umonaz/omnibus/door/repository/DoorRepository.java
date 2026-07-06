package umonaz.omnibus.door.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.door.domain.model.Door;

public interface DoorRepository extends JpaRepository<Door, UUID> {

    Boolean existsByUserId(final UUID id);

    @EntityGraph(
            attributePaths = {
                "user",
                "currentDoorDecoration",
                "currentDoorDecoration.paint",
                "currentDoorDecoration.paint.image",
                "currentDoorDecoration.handle",
                "currentDoorDecoration.handle.image",
                "currentDoorDecoration.handle.variants",
                "currentDoorDecoration.handle.variants.image",
                "currentDoorDecoration.signs",
                "currentDoorDecoration.signs.sign",
                "currentDoorDecoration.signs.sign.image"
            })
    @Override
    Optional<Door> findById(UUID id);

    @EntityGraph(
            attributePaths = {
                "user",
                "currentDoorDecoration",
                "currentDoorDecoration.paint",
                "currentDoorDecoration.paint.image",
                "currentDoorDecoration.handle",
                "currentDoorDecoration.handle.image",
                "currentDoorDecoration.handle.variants",
                "currentDoorDecoration.handle.variants.image",
                "currentDoorDecoration.signs",
                "currentDoorDecoration.signs.sign",
                "currentDoorDecoration.signs.sign.image"
            })
    Optional<Door> findByUserId(final UUID userId);
}
