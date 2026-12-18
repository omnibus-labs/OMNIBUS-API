package umonaz.omnibus.room.facade;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
import umonaz.omnibus.room.projection.RoomVisitCount;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.rdb.entity.RoomVisit;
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

    // service
    private final RoomService roomService;

    // facade
    private final KnockFacade knockFacade;

    // port
    private final RelationLoader relationLoader;

    // repository
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final RoomVisitRepository roomVisitRepository;

    // 유저 정보를 찾아서 개인 방을 조회 방이 존재하지 않으면 새로 생성
    public Room findMyRoomOrDefault(final UUID userId) {
        return roomService.findMyRoomOrDefault(userId);
    }

    @Transactional(readOnly = true)
    public RoomEntry checkEntry(final UUID targetUserId, final UUID viewerUserId) {
        final VisitPermission visitPermission = findVisitPermission(targetUserId);
        return RoomEntry.of(visitPermission, allows(visitPermission, targetUserId, viewerUserId));
    }

    @Transactional
    public Room findVisitableRoom(final UUID targetUserId, final UUID viewerUserId) {
        final VisitPermission visitPermission = findVisitPermission(targetUserId);

        if (!allows(visitPermission, targetUserId, viewerUserId)
                && !knockFacade.checkVisitAccess(viewerUserId, targetUserId).canVisit()) {
            throw new RoomEntryForbiddenException(visitPermission);
        }

        recordVisit(targetUserId, viewerUserId);

        final Users target = getUserUseCase.execute(targetUserId);
        return Objects.isNull(target.getRoom()) ? emptyRoomOf(target) : target.getRoom();
    }

    public Room patchRoom(final RoomCommand roomCommand, final UUID userId) {
        roomService.patchRoom(roomCommand, userId);

        return getUserUseCase.execute(userId).getRoom();
    }

    @Transactional(readOnly = true)
    public RoomVisitCount countVisits(final UUID ownerUserId) {
        return roomVisitRepository.countVisits(ownerUserId, LocalDate.now(RoomVisit.VISIT_ZONE));
    }

    private void recordVisit(final UUID targetUserId, final UUID viewerUserId) {
        if (targetUserId.equals(viewerUserId)) {
            return;
        }

        final LocalDateTime now = LocalDateTime.now(RoomVisit.VISIT_ZONE);
        roomVisitRepository.recordVisit(UUID.randomUUID(), now, targetUserId, viewerUserId, now.toLocalDate());
    }

    private VisitPermission findVisitPermission(final UUID targetUserId) {
        if (!userRepository.existsById(targetUserId)) {
            throw new UserNotFoundException();
        }

        return roomRepository.findVisitPermissionByUserId(targetUserId).orElse(VisitPermission.PRIVATE_ONLY);
    }

    private boolean allows(final VisitPermission visitPermission, final UUID targetUserId, final UUID viewerUserId) {
        final boolean inyeon = visitPermission == VisitPermission.INYEON_ONLY
                && relationLoader.existsAcceptedBetween(viewerUserId, targetUserId);

        return visitPermission.allows(targetUserId, viewerUserId, inyeon);
    }

    private Room emptyRoomOf(final Users user) {
        final Room room = Room.empty();
        room.setUser(user);
        return room;
    }
}
