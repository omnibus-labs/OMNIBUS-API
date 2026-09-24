package umonaz.omnibus.room;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.usecase.GetInteriorUseCase;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.rdb.entity.current.CurrentInterior;
import umonaz.omnibus.room.rdb.entity.current.CurrentProp;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.users.usecase.GetUserForRoomUseCase;

/**
 * 방의 조회·생성·저장. 트랜잭션 경계가 여기 있다.
 *
 * <p>꾸미기 저장은 영속 상태의 방을 고쳐 더티 체킹으로 반영한다. 저장을 트랜잭션 밖으로 내보내 분리된 엔티티를 {@code save} 로
 * 병합하면 소품 컬렉션의 고아 제거가 병합 규칙에 걸려 다르게 동작한다. 쓰기 규칙은 그대로 두고, 응답용 재조회만
 * {@link umonaz.omnibus.room.facade.RoomFacade} 가 이 트랜잭션 밖에서 한다.
 */
@Service
@RequiredArgsConstructor
public class RoomService {

    private final GetUserForRoomUseCase getUserUseCase;
    private final GetInteriorUseCase getInteriorUseCase;
    private final UserRepository userRepository;

    /** 유저의 방을 조회한다. 방이 없으면 새로 만든다. */
    @Transactional
    public Room findMyRoomOrDefault(final UUID userId) {
        final Users user = getUserUseCase.execute(userId);
        return Objects.isNull(user.getRoom()) ? createRoom(user) : user.getRoom();
    }

    /** 빈 방을 만든다. */
    @Transactional
    public Room createRoom(final Users user) {
        return userRepository.save(user.setRelationShip(Room.empty())).getRoom();
    }

    /**
     * 요청에 담긴 항목만 방에 덮어쓴다.
     *
     * <p>돌려주는 방은 저장 결과일 뿐, 응답에 그대로 실을 수 있는 상태가 아니다. {@code open-in-view} 가 꺼져 있어
     * {@code RoomResponse} 를 조립하는 컨트롤러 시점엔 세션이 닫혀 있는데, 이 트랜잭션이 올려 둔 인스턴스는 그때 만들어진
     * 지연 로딩 프록시(방 주인의 프로필 이미지, 소품 이미지 등)를 그대로 들고 있다. 응답용 방은 이 트랜잭션이 커밋된 뒤
     * {@link umonaz.omnibus.room.facade.RoomFacade#patchRoom} 이 다시 읽어 만든다.
     */
    @Transactional
    public Room patchRoom(final RoomCommand roomCommand, final UUID userId) {
        final Room room = findMyRoomOrDefault(userId);
        final CurrentInterior currentInterior = room.getCurrentInterior();

        When.of(roomCommand)
                .when((rq) -> rq.existsCurrentWall(), (rq) -> {
                    Wall wall = getInteriorUseCase.execute(
                            UUID.fromString(rq.wallParam().wallId()), Wall.class);
                    currentInterior.setRelationShip(wall, rq.wallParam().toEntity(wall));
                })
                .when((rq) -> rq.existsCurrentFloor(), (rq) -> {
                    Floor floor = getInteriorUseCase.execute(
                            UUID.fromString(rq.floorParam().floorId()), Floor.class);
                    currentInterior.setRelationShip(floor, rq.floorParam().toEntity(floor));
                })
                .when(RoomCommand::existsCurrentProps, (rq) -> {
                    List<UUID> requestedPropIds = rq.currentPropParams().stream()
                            .map(param -> UUID.fromString(param.propId()))
                            .toList();

                    Map<UUID, Prop> catalog = requestedPropIds.isEmpty()
                            ? Collections.emptyMap()
                            : getInteriorUseCase.execute(requestedPropIds, Prop.class).stream()
                                    .collect(Collectors.toMap(Prop::getId, Function.identity()));

                    Map<UUID, CurrentProp> placed = currentInterior.getCurrentProps().stream()
                            .collect(Collectors.toMap(prop -> prop.getId().getPropId(), Function.identity()));

                    // 요청 목록이 방에 놓일 소품의 전부다. 여기 없는 소품은 갈아 끼우면서 지워진다.
                    currentInterior.setRelationShip(rq.currentPropParams().stream()
                            .map(param -> placeProp(currentInterior, catalog, placed, param))
                            .toList());
                })
                .when(RoomCommand::existsVisitPermission, (rq) -> room.changeVisitPermission(rq.visitPermission()));
        return room;
    }

    /**
     * 요청 한 줄을 방에 놓을 소품으로 바꾼다.
     *
     * <p>이미 놓여 있던 소품은 그 인스턴스를 그대로 쓰고 설정만 덮어쓴다. 같은 자리에 새 인스턴스를 만들어 넣으면
     * 하이버네이트가 지웠다 다시 넣는 것으로 보아, 바뀐 것이 좌표뿐인 저장에도 삭제와 삽입이 나간다.
     *
     * <p>카탈로그에 없는 소품 아이디는 여기까지 오지 않는다. 요청 시점에 {@code @ExistInterior} 가 막는다.
     */
    private static CurrentProp placeProp(
            final CurrentInterior currentInterior,
            final Map<UUID, Prop> catalog,
            final Map<UUID, CurrentProp> placed,
            final CurrentPropParam param) {
        final UUID propId = UUID.fromString(param.propId());
        final CurrentProp alreadyPlaced = placed.get(propId);

        if (Objects.nonNull(alreadyPlaced)) {
            alreadyPlaced.setSettings(param.toEntity(alreadyPlaced.getProp()));
            return alreadyPlaced;
        }

        final Prop prop = catalog.get(propId);
        return CurrentProp.of(prop, currentInterior, param.toEntity(prop));
    }

    private static class When<T> {

        private final T t;

        private When(T t) {
            this.t = t;
        }

        static <T> When<T> of(T t) {
            return new When<>(t);
        }

        When<T> when(Predicate<? super T> predicate, Consumer<? super T> consumer) {
            if (predicate.test(t)) {
                consumer.accept(t);
            }
            return this;
        }
    }
}
