package umonaz.omnibus.room.facade;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.knock.facade.KnockFacade;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.room.RoomService;
import umonaz.omnibus.room.exception.RoomEntryForbiddenException;
import umonaz.omnibus.room.projection.RoomEntry;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.repository.RoomRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.users.usecase.GetUserForRoomUseCase;

@Service
@RequiredArgsConstructor
public class RoomFacade {

    // service - usecase
    private final GetUserForRoomUseCase getUserUseCase;

    // service
    private final RoomService roomService;

    // facade
    private final KnockFacade knockFacade;

    // port
    private final RelationLoader relationLoader;

    // repository
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;

    // 유저 정보를 찾아서 개인 방을 조회
    // 방이 존재하지 않으면 새로 생성
    public Room findMyRoomOrDefault(final UUID userId) {
        return roomService.findMyRoomOrDefault(userId);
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
     */
    @Transactional(readOnly = true)
    public Room findVisitableRoom(final UUID targetUserId, final UUID viewerUserId) {
        final VisitPermission visitPermission = findVisitPermission(targetUserId);

        if (!allows(visitPermission, targetUserId, viewerUserId)
                && !knockFacade.checkVisitAccess(viewerUserId, targetUserId).canVisit()) {
            throw new RoomEntryForbiddenException(visitPermission);
        }

        final Users target = getUserUseCase.execute(targetUserId);
        return Objects.isNull(target.getRoom()) ? emptyRoomOf(target) : target.getRoom();
    }

    // 유저 정보를 찾아서 개인 방의 꾸미기를 패치
    public Room patchRoom(final RoomCommand roomCommand, final UUID userId) {
        return roomService.patchRoom(roomCommand, userId);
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
}
