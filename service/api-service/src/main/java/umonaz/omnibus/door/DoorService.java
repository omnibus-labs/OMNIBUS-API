package umonaz.omnibus.door;

import java.util.List;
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
        doorRepository.save(door);
        return doorRepository.findWithDetailsById(door.getId()).orElseThrow(DoorNotFoundException::new);
    }

    /**
     * 무료 지우개 1회 사용을 확정하고 남은 잔량을 돌려준다.
     *
     * <p>차감할 잔량이 없으면 갱신 행 수가 0 이라 예외로 바꾼다. 호출 전에 문을 조회해 두므로 0 은 언제나 잔량 부족이다.
     *
     * <p>차감과 잔량 조회를 한 트랜잭션에 묶어, 응답에 실린 값이 다른 요청의 차감 결과와 섞이지 않게 한다.
     */
    @Transactional
    public Integer useFreeEraser(final UUID doorId) {
        if (doorRepository.decreaseEraserCount(doorId) == 0) {
            throw new InsufficientFreeEraserException();
        }
        return doorRepository.findEraserCountById(doorId).orElseThrow(DoorNotFoundException::new);
    }

    public Door findDoor(final String doorId) {
        return doorRepository.findWithDetailsById(UUID.fromString(doorId)).orElseThrow(DoorNotFoundException::new);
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
