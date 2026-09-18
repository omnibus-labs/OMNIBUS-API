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

    /**
     * 꾸미기를 저장한다. 돌려주는 문은 저장 결과일 뿐, 응답에 그대로 실을 수 있는 상태가 아니다.
     *
     * <p>예전에는 여기서 {@code save} 뒤에 다시 읽어 응답용 문을 만들었다. 같은 트랜잭션 안의 재조회로는 연관이 채워지지 않는다.
     * {@code findById} 는 {@code EntityManager.find} 라 영속성 컨텍스트에 이미 올라온 인스턴스를 그대로 돌려주고
     * {@code @EntityGraph} 를 건너뛰고, fetch join 을 쓰더라도 {@code save} 가 올려 둔 인스턴스가 그대로 나와 그때 만들어진
     * 지연 로딩 프록시(문 주인의 프로필 이미지 등)가 초기화되지 않은 채 남는다.
     *
     * <p>그래서 응답용 재조회는 이 트랜잭션이 커밋된 뒤 {@code DoorFacade.patchDoor} 에서 한다. 영속성 컨텍스트가 갈리고
     * 나면 {@link #findDoor} 가 연관을 처음부터 읽어 온다.
     */
    @Transactional
    public Door updateDoor(final Door door) {
        return doorRepository.save(door);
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

    /**
     * 문 하나를 응답에 실을 그래프까지 읽는다.
     *
     * <p>주인(users)이 없는 문(고아 문)은 없는 문과 같이 {@link DoorNotFoundException} 으로 돌려보낸다. 행은 남아 있어도 주인
     * 이름·인연 여부를 그릴 수 없어 표시할 수 없는 문이고, 그대로 내보내면 응답을 조립하는 컨트롤러의 {@code door.getUser().getId()}
     * 에서 NPE(500)가 난다. Universe 목록이 고아 문을 빼는 것과 같은 기준이다.
     */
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
