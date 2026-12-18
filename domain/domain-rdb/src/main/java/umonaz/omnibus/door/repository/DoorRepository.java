package umonaz.omnibus.door.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.door.domain.model.Door;

public interface DoorRepository extends JpaRepository<Door, UUID> {

    Boolean existsByUserId(final UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            value =
                    """
        update Door door
        set door.eraserCount = door.eraserCount - 1
        where door.id = :doorId
          and door.eraserCount > 0
        """)
    int decreaseEraserCount(UUID doorId);

    @Query("select door.eraserCount from Door door where door.id = :doorId")
    Optional<Integer> findEraserCountById(UUID doorId);

    @EntityGraph(
            attributePaths = {
                "user",
                "user.image",
                "doodleImage",
                "postits",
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
    Optional<Door> findWithDetailsById(final UUID id);

    @EntityGraph(
            attributePaths = {
                "user",
                "user.image",
                "doodleImage",
                "postits",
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

    boolean existsByDoodleImage_Id(final UUID assetId);
}
