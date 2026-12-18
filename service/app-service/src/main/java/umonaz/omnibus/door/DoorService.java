package umonaz.omnibus.door;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.door.domain.command.PageCommand;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.exception.DoorNotFoundException;
import umonaz.omnibus.door.exception.InsufficientFreeEraserException;
import umonaz.omnibus.door.port.out.DoorLoader;
import umonaz.omnibus.door.repository.DoorRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoorService {

    private final DoorLoader doorLoader;
    private final DoorRepository doorRepository;

    @Transactional
    public Door createDoor(final Door door) {
        return doorRepository.save(door);
    }

    @Transactional
    public Door updateDoor(final Door door) {
        return doorRepository.save(door);
    }

    @Transactional
    public Integer useFreeEraser(final UUID doorId) {
        if (doorRepository.decreaseEraserCount(doorId) == 0) {
            throw new InsufficientFreeEraserException();
        }
        return doorRepository.findEraserCountById(doorId).orElseThrow(DoorNotFoundException::new);
    }

    public Door findDoor(final String doorId) {
        return doorRepository
                .findWithDetailsById(UUID.fromString(doorId))
                .filter(door -> Objects.nonNull(door.getUser()))
                .orElseThrow(DoorNotFoundException::new);
    }

    public Door findDoorForUser(final String userId) {
        return doorRepository.findByUserId(UUID.fromString(userId)).orElseThrow(DoorNotFoundException::new);
    }

    public Page<Door> findDoors(final PageCommand doorPage) {
        return doorLoader.loadWithPageAndSort(doorPage.getPage(), doorPage.sort());
    }

    public Boolean existsDoorForUser(final String userId) {
        return doorRepository.existsByUserId(UUID.fromString(userId));
    }

    public List<Door> findDoors() {
        return doorRepository.findAll();
    }
}
