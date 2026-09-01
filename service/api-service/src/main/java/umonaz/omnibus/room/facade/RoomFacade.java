package umonaz.omnibus.room.facade;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.usecase.GetInteriorUseCase;
import umonaz.omnibus.knock.facade.KnockFacade;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.room.exception.RoomEntryForbiddenException;
import umonaz.omnibus.room.projection.RoomEntry;
import umonaz.omnibus.room.projection.RoomVisitCount;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.rdb.entity.RoomVisit;
import umonaz.omnibus.room.rdb.entity.current.CurrentInterior;
import umonaz.omnibus.room.rdb.entity.current.CurrentProp;
import umonaz.omnibus.room.repository.RoomRepository;
import umonaz.omnibus.room.repository.RoomVisitRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.users.usecase.GetUserForRoomUseCase;

@Service
@RequiredArgsConstructor
public class RoomFacade {

    // service - usecase
    private final GetUserForRoomUseCase getUserUseCase;
    private final GetInteriorUseCase getInteriorUseCase;

    // facade
    private final KnockFacade knockFacade;

    // port
    private final RelationLoader relationLoader;

    // repository
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final RoomVisitRepository roomVisitRepository;

    // 유저 정보를 찾아서 개인 방을 조회
    // 방이 존재하지 않으면 새로 생성
    public Room findMyRoomOrDefault(final UUID userId) {
        // 유저 검증
        Users user = getUserUseCase.execute(userId);

        return getOrHandle(user.getRoom(), () -> createRoom(user));
    }

    /**
     * 뷰어가 대상 사용자의 방에 들어갈 수 있는지 판단한다.
     *
     * <p>피드의 도어 목록은 캐시·페이지네이션으로 스냅샷이 낡을 수 있어, 문 손잡이를 누른 시점에 서버가 다시 판단한다. 목록을 받아 둔 뒤 상대가 권한을
     * 좁혔더라도 이 조회가 최신 값을 본다.
     *
     * <p>방을 아직 만들지 않은 사용자는 컬럼 DEFAULT 와 같은 「나만 보기」로 본다. 방이 없다는 것은 아직 아무것도 열지 않았다는 뜻이라, 열려 있다고
     * 보는 쪽이 사용자가 하지 않은 선택을 대신 하는 셈이다. 조회 경로라 대신 방을 만들어 주지 않는다.
     */
    @Transactional(readOnly = true)
    public RoomEntry checkEntry(final UUID targetUserId, final UUID viewerUserId) {
        final VisitPermission visitPermission = findVisitPermission(targetUserId);
        return RoomEntry.of(visitPermission, allows(visitPermission, targetUserId, viewerUserId));
    }

    /**
     * 뷰어에게 보여 줄 대상 사용자의 방. 벽·바닥·소품까지 실어 준다.
     *
     * <p>입장 판정을 여기서 한 번 더 한다. {@link #checkEntry} 는 문 손잡이를 누른 시점의 판단일 뿐이고, 그 응답을 받은 뒤 상대가 권한을
     * 좁히거나 노크 허가가 만료될 수 있다. 데이터를 실제로 내려보내는 쪽이 마지막으로 본다.
     *
     * <p>권한에 막혀도 노크로 받은 한시적 허가가 살아 있으면 들여보낸다. 「인연에게만」인 방을 노크로 여는 것이 노크 기능 자체라, 두 판단은 OR 이다.
     * 권한으로 이미 통과한 뷰어에게는 노크를 조회하지 않는다.
     *
     * <p>방을 아직 만들지 않은 사용자도 판정을 통과하면 빈 방을 돌려준다. {@link #checkEntry} 가 그런 사용자를 「나만 보기」로 보므로 통과하는 쪽은
     * 주인 자신이거나 노크 허가를 받은 뷰어이고, 그때 404 를 내면 판정과 데이터 조회의 결론이 어긋난다. 조회 경로라 대신 방을 만들어 주지는 않아
     * {@code roomId} 는 비어 있다.
     *
     * <p>조회지만 쓰기 트랜잭션이다. 주인이 보는 조회수를 여기서 남긴다. 문을 열어 준 시점이 곧 방문이고, 막힌 요청은 위에서 예외로 끝나 세지 않는다.
     * 입장 가부만 묻는 {@link #checkEntry} 로는 세지 않는다. 손잡이를 눌렀을 뿐 아직 들어오지 않았다.
     */
    @Transactional
    public Room findVisitableRoom(final UUID targetUserId, final UUID viewerUserId) {
        final VisitPermission visitPermission = findVisitPermission(targetUserId);

        if (!allows(visitPermission, targetUserId, viewerUserId)
                && !knockFacade.checkVisitAccess(viewerUserId, targetUserId).canVisit()) {
            throw new RoomEntryForbiddenException(visitPermission);
        }

        recordVisit(targetUserId, viewerUserId);

        final Users target = getUserUseCase.execute(targetUserId);
        return getOrHandle(target.getRoom(), () -> emptyRoomOf(target));
    }

    /**
     * 방 주인이 보는 오늘·누적 조회수. 같은 사람이 같은 날 몇 번 들어와도 그 날짜에는 한 번으로 센다.
     *
     * <p>남의 조회수를 볼 일이 없어 로그인 사용자 자신만 부른다. 방을 아직 만들지 않았어도 기록은 주인 사용자에 붙으므로 그대로 0 이 나온다.
     */
    @Transactional(readOnly = true)
    public RoomVisitCount countVisits(final UUID ownerUserId) {
        return roomVisitRepository.countVisits(ownerUserId, LocalDate.now(RoomVisit.VISIT_ZONE));
    }

    /**
     * 방문을 하루 한 행으로 남긴다. 이미 오늘 기록이 있으면 아무 일도 일어나지 않는다.
     *
     * <p>주인이 자기 방을 여는 것은 세지 않는다. 자기 방을 여는 것은 조회가 아니라 꾸미기의 시작이라, 세면 숫자가 사용자 행동과 어긋난다.
     */
    private void recordVisit(final UUID targetUserId, final UUID viewerUserId) {
        if (targetUserId.equals(viewerUserId)) {
            return;
        }

        final LocalDateTime now = LocalDateTime.now(RoomVisit.VISIT_ZONE);
        roomVisitRepository.recordVisit(UUID.randomUUID(), now, targetUserId, viewerUserId, now.toLocalDate());
    }

    /** 대상의 방문 권한. 방이 없으면 컬럼 DEFAULT 와 같은 「나만 보기」로 본다. */
    private VisitPermission findVisitPermission(final UUID targetUserId) {
        if (!userRepository.existsById(targetUserId)) {
            throw new UserNotFoundException();
        }

        return roomRepository.findVisitPermissionByUserId(targetUserId).orElse(VisitPermission.PRIVATE_ONLY);
    }

    /** 인연 조회는 「인연에게만」일 때만 한다. 나머지 두 설정은 결과가 인연 여부와 무관하다. */
    private boolean allows(final VisitPermission visitPermission, final UUID targetUserId, final UUID viewerUserId) {
        final boolean inyeon = visitPermission == VisitPermission.INYEON_ONLY
                && relationLoader.existsAcceptedBetween(viewerUserId, targetUserId);

        return visitPermission.allows(targetUserId, viewerUserId, inyeon);
    }

    /** 저장하지 않는 빈 방. 주인 정보만 실려 앱이 이름·프로필로 화면을 그릴 수 있다. */
    private Room emptyRoomOf(final Users user) {
        final Room room = Room.empty();
        room.setUser(user);
        return room;
    }

    @Transactional
    public Room createRoom(Users user) {
        // 빈방 생성
        return userRepository.save(user.setRelationShip(Room.empty())).getRoom();
    }

    @Transactional
    public Room patchRoom(RoomCommand roomCommand, UUID userId) {
        // 유저 정보를 찾아서 개인 방을 조회
        // 방이 존재하지 않으면 새로 생성
        Room room = findMyRoomOrDefault(userId);
        final CurrentInterior currentInterior = room.getCurrentInterior();

        // 방 정보 업데이트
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
                .when((rq) -> rq.existsCurrentSign(), (rq) -> {
                    List<UUID> ids = rq.currentPropParams().stream()
                            .map(cr -> UUID.fromString(cr.propId()))
                            .toList();

                    List<Prop> props = getInteriorUseCase.execute(ids, Prop.class);

                    Map<UUID, Prop> byId =
                            props.stream().collect(Collectors.toMap((prop) -> prop.getId(), Function.identity()));

                    Map<UUID, CurrentProp> byExistId =
                            (currentInterior.getCurrentProps().isEmpty())
                                    ? Collections.emptyMap()
                                    : currentInterior.getCurrentProps().stream()
                                            .collect(Collectors.toMap(
                                                    (prop) -> prop.getId().getPropId(), Function.identity()));

                    List<CurrentProp> currentProps = rq.currentPropParams().stream()
                            .filter(rq_ -> {
                                UUID inspectId = UUID.fromString(rq_.propId());
                                if (byExistId.containsKey(inspectId)) {
                                    CurrentProp currentProp = byExistId.get(inspectId);
                                    currentProp.setSettings(rq_.toEntity(currentProp.getProp()));
                                    return false;
                                }
                                return true;
                            })
                            .map(rq_ -> {
                                Prop prop = byId.get(UUID.fromString(rq_.propId()));
                                return CurrentProp.of(
                                        byId.get(UUID.fromString(rq_.propId())), currentInterior, rq_.toEntity(prop));
                            })
                            .collect(Collectors.toList());

                    // 값 초기화
                    currentInterior.setRelationShip(currentProps);
                })
                .when(RoomCommand::existsVisitPermission, (rq) -> room.changeVisitPermission(rq.visitPermission()));
        return room;
    }

    private <T> T getOrHandle(T obj, Supplier<? extends T> ifNull) {
        if (Objects.isNull(obj)) {
            return ifNull.get();
        }
        return obj;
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
