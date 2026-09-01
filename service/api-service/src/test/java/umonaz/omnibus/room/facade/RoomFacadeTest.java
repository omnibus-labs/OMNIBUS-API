package umonaz.omnibus.room.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.interior.usecase.GetInteriorUseCase;
import umonaz.omnibus.knock.facade.KnockFacade;
import umonaz.omnibus.knock.projection.VisitAccess;
import umonaz.omnibus.relation.port.out.RelationLoader;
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

@ExtendWith(MockitoExtension.class)
@DisplayName("RoomFacade")
class RoomFacadeTest {

    @Mock
    private GetUserForRoomUseCase getUserUseCase;

    @Mock
    private GetInteriorUseCase getInteriorUseCase;

    @Mock
    private KnockFacade knockFacade;

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private RoomVisitRepository roomVisitRepository;

    @InjectMocks
    private RoomFacade roomFacade;

    private final UUID targetUserId = UUID.randomUUID();
    private final UUID viewerUserId = UUID.randomUUID();

    private void givenTargetPermission(final VisitPermission visitPermission) {
        given(userRepository.existsById(targetUserId)).willReturn(true);
        given(roomRepository.findVisitPermissionByUserId(targetUserId)).willReturn(Optional.of(visitPermission));
    }

    @Nested
    @DisplayName("입장 판단")
    class CheckEntry {

        @Test
        @DisplayName("모두 개방이면 인연을 조회하지 않고 통과시킨다")
        void openToAllSkipsRelationLookup() {
            givenTargetPermission(VisitPermission.OPEN_TO_ALL);

            RoomEntry roomEntry = roomFacade.checkEntry(targetUserId, viewerUserId);

            assertThat(roomEntry.canEnter()).isTrue();
            assertThat(roomEntry.reasonCode()).isNull();
            then(relationLoader).should(never()).existsAcceptedBetween(any(), any());
        }

        @Test
        @DisplayName("인연에게만 — 인연이면 통과시킨다")
        void inyeonOnlyAllowsInyeon() {
            givenTargetPermission(VisitPermission.INYEON_ONLY);
            given(relationLoader.existsAcceptedBetween(viewerUserId, targetUserId))
                    .willReturn(true);

            assertThat(roomFacade.checkEntry(targetUserId, viewerUserId).canEnter())
                    .isTrue();
        }

        @Test
        @DisplayName("인연에게만 — 인연이 아니면 사유와 함께 막는다")
        void inyeonOnlyBlocksStranger() {
            givenTargetPermission(VisitPermission.INYEON_ONLY);
            given(relationLoader.existsAcceptedBetween(viewerUserId, targetUserId))
                    .willReturn(false);

            RoomEntry roomEntry = roomFacade.checkEntry(targetUserId, viewerUserId);

            assertThat(roomEntry.canEnter()).isFalse();
            assertThat(roomEntry.reasonCode()).isEqualTo("FORBIDDEN_NOT_INYEON");
        }

        @Test
        @DisplayName("나만 보기 — 인연을 조회하지 않고 막는다")
        void privateOnlyBlocksVisitor() {
            givenTargetPermission(VisitPermission.PRIVATE_ONLY);

            RoomEntry roomEntry = roomFacade.checkEntry(targetUserId, viewerUserId);

            assertThat(roomEntry.canEnter()).isFalse();
            assertThat(roomEntry.reasonCode()).isEqualTo("FORBIDDEN_PRIVATE");
            then(relationLoader).should(never()).existsAcceptedBetween(any(), any());
        }

        @Test
        @DisplayName("나만 보기여도 주인 자신은 들어간다")
        void privateOnlyAllowsOwner() {
            givenTargetPermission(VisitPermission.PRIVATE_ONLY);

            assertThat(roomFacade.checkEntry(targetUserId, targetUserId).canEnter())
                    .isTrue();
        }

        @Test
        @DisplayName("방을 아직 만들지 않은 사용자는 나만 보기로 보고 막는다")
        void missingRoomFallsBackToPrivate() {
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(roomRepository.findVisitPermissionByUserId(targetUserId)).willReturn(Optional.empty());

            RoomEntry roomEntry = roomFacade.checkEntry(targetUserId, viewerUserId);

            assertThat(roomEntry.canEnter()).isFalse();
            assertThat(roomEntry.reasonCode()).isEqualTo("FORBIDDEN_PRIVATE");
        }

        @Test
        @DisplayName("방을 아직 만들지 않았어도 주인 자신은 들어간다")
        void missingRoomStillAllowsOwner() {
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(roomRepository.findVisitPermissionByUserId(targetUserId)).willReturn(Optional.empty());

            assertThat(roomFacade.checkEntry(targetUserId, targetUserId).canEnter())
                    .isTrue();
        }

        @Test
        @DisplayName("조회만 하고 대상의 방을 만들지 않는다")
        void doesNotCreateTargetRoom() {
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(roomRepository.findVisitPermissionByUserId(targetUserId)).willReturn(Optional.empty());

            roomFacade.checkEntry(targetUserId, viewerUserId);

            then(userRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("없는 사용자는 판정하지 않고 예외로 막는다")
        void rejectsUnknownUser() {
            given(userRepository.existsById(targetUserId)).willReturn(false);

            assertThatThrownBy(() -> roomFacade.checkEntry(targetUserId, viewerUserId))
                    .isInstanceOf(UserNotFoundException.class);
            then(roomRepository).should(never()).findVisitPermissionByUserId(any());
        }
    }

    @Nested
    @DisplayName("방문 권한 수정")
    class PatchVisitPermission {

        private Room roomOf(final UUID userId) {
            Room room = Room.empty();
            Users.builder().id(userId).build().setRelationShip(room);
            return room;
        }

        @Test
        @DisplayName("보낸 권한으로 교체한다")
        void appliesRequestedPermission() {
            Room room = roomOf(viewerUserId);
            given(getUserUseCase.execute(viewerUserId)).willReturn(room.getUser());

            roomFacade.patchRoom(
                    RoomCommand.builder()
                            .visitPermission(VisitPermission.PRIVATE_ONLY)
                            .build(),
                    viewerUserId);

            assertThat(room.getVisitPermission()).isEqualTo(VisitPermission.PRIVATE_ONLY);
        }

        @Test
        @DisplayName("권한을 보내지 않으면 기존 값을 유지한다")
        void keepsPermissionWhenAbsent() {
            Room room = roomOf(viewerUserId);
            room.changeVisitPermission(VisitPermission.INYEON_ONLY);
            given(getUserUseCase.execute(viewerUserId)).willReturn(room.getUser());

            roomFacade.patchRoom(RoomCommand.builder().build(), viewerUserId);

            assertThat(room.getVisitPermission()).isEqualTo(VisitPermission.INYEON_ONLY);
        }

        @Test
        @DisplayName("새로 만든 방은 나만 보기로 시작한다")
        void newRoomDefaultsToPrivate() {
            assertThat(Room.empty().getVisitPermission()).isEqualTo(VisitPermission.PRIVATE_ONLY);
        }

        @Test
        @DisplayName("빌더로 만든 방도 나만 보기로 시작한다")
        void builtRoomDefaultsToPrivate() {
            assertThat(Room.builder().build().getVisitPermission()).isEqualTo(VisitPermission.PRIVATE_ONLY);
        }
    }

    @Nested
    @DisplayName("타인 방 조회")
    class FindVisitableRoom {

        private Users targetWithRoom() {
            Room room = Room.empty();
            Users target = Users.builder()
                    .id(targetUserId)
                    .name("홍길동")
                    .userCode("APPLE-0042")
                    .build();
            target.setRelationShip(room);
            return target;
        }

        private void givenVisitGranted(final boolean granted) {
            given(knockFacade.checkVisitAccess(viewerUserId, targetUserId))
                    .willReturn(granted ? new VisitAccess(true, 3600L) : new VisitAccess(false, 0L));
        }

        @Test
        @DisplayName("모두 개방이면 방 데이터를 내려준다")
        void openToAllReturnsRoom() {
            givenTargetPermission(VisitPermission.OPEN_TO_ALL);
            Users target = targetWithRoom();
            given(getUserUseCase.execute(targetUserId)).willReturn(target);

            assertThat(roomFacade.findVisitableRoom(targetUserId, viewerUserId)).isEqualTo(target.getRoom());
        }

        @Test
        @DisplayName("권한으로 통과한 뷰어에게는 노크 허가를 조회하지 않는다")
        void allowedViewerSkipsVisitAccessLookup() {
            givenTargetPermission(VisitPermission.OPEN_TO_ALL);
            given(getUserUseCase.execute(targetUserId)).willReturn(targetWithRoom());

            roomFacade.findVisitableRoom(targetUserId, viewerUserId);

            then(knockFacade).should(never()).checkVisitAccess(any(), any());
        }

        @Test
        @DisplayName("인연이 아니면 FORBIDDEN_NOT_INYEON 으로 막는다")
        void inyeonOnlyBlocksStranger() {
            givenTargetPermission(VisitPermission.INYEON_ONLY);
            given(relationLoader.existsAcceptedBetween(viewerUserId, targetUserId))
                    .willReturn(false);
            givenVisitGranted(false);

            assertThatThrownBy(() -> roomFacade.findVisitableRoom(targetUserId, viewerUserId))
                    .isInstanceOf(RoomEntryForbiddenException.class)
                    .extracting(ex ->
                            ((RoomEntryForbiddenException) ex).getErrorCode().code())
                    .isEqualTo("FORBIDDEN_NOT_INYEON");
            then(getUserUseCase).should(never()).execute(any());
        }

        @Test
        @DisplayName("나만 보기는 FORBIDDEN_PRIVATE 로 막는다")
        void privateOnlyBlocksVisitor() {
            givenTargetPermission(VisitPermission.PRIVATE_ONLY);
            givenVisitGranted(false);

            assertThatThrownBy(() -> roomFacade.findVisitableRoom(targetUserId, viewerUserId))
                    .isInstanceOf(RoomEntryForbiddenException.class)
                    .extracting(ex ->
                            ((RoomEntryForbiddenException) ex).getErrorCode().code())
                    .isEqualTo("FORBIDDEN_PRIVATE");
        }

        @Test
        @DisplayName("노크로 받은 방문 허가가 살아 있으면 권한에 막혀도 들여보낸다")
        void visitGrantOverridesPermission() {
            givenTargetPermission(VisitPermission.INYEON_ONLY);
            given(relationLoader.existsAcceptedBetween(viewerUserId, targetUserId))
                    .willReturn(false);
            givenVisitGranted(true);
            Users target = targetWithRoom();
            given(getUserUseCase.execute(targetUserId)).willReturn(target);

            assertThat(roomFacade.findVisitableRoom(targetUserId, viewerUserId)).isEqualTo(target.getRoom());
        }

        @Test
        @DisplayName("나만 보기여도 주인 자신은 자기 방을 본다")
        void privateOnlyAllowsOwner() {
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(roomRepository.findVisitPermissionByUserId(targetUserId))
                    .willReturn(Optional.of(VisitPermission.PRIVATE_ONLY));
            Users target = targetWithRoom();
            given(getUserUseCase.execute(targetUserId)).willReturn(target);

            assertThat(roomFacade.findVisitableRoom(targetUserId, targetUserId)).isEqualTo(target.getRoom());
        }

        @Test
        @DisplayName("방이 없는 사용자는 나만 보기로 보고 FORBIDDEN_PRIVATE 로 막는다")
        void missingRoomBlocksVisitor() {
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(roomRepository.findVisitPermissionByUserId(targetUserId)).willReturn(Optional.empty());
            givenVisitGranted(false);

            assertThatThrownBy(() -> roomFacade.findVisitableRoom(targetUserId, viewerUserId))
                    .isInstanceOf(RoomEntryForbiddenException.class)
                    .extracting(ex ->
                            ((RoomEntryForbiddenException) ex).getErrorCode().code())
                    .isEqualTo("FORBIDDEN_PRIVATE");
            then(getUserUseCase).should(never()).execute(any());
        }

        @Test
        @DisplayName("방이 없는 주인에게는 저장하지 않는 빈 방으로 내려준다")
        void missingRoomFallsBackToEmptyRoom() {
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(roomRepository.findVisitPermissionByUserId(targetUserId)).willReturn(Optional.empty());
            Users target = Users.builder().id(targetUserId).name("홍길동").build();
            given(getUserUseCase.execute(targetUserId)).willReturn(target);

            Room room = roomFacade.findVisitableRoom(targetUserId, targetUserId);

            assertThat(room.getId()).isNull();
            assertThat(room.getUser()).isEqualTo(target);
            assertThat(room.getCurrentInterior().getCurrentProps()).isEmpty();
            then(userRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("없는 사용자는 방을 읽지 않고 예외로 막는다")
        void rejectsUnknownUser() {
            given(userRepository.existsById(targetUserId)).willReturn(false);

            assertThatThrownBy(() -> roomFacade.findVisitableRoom(targetUserId, viewerUserId))
                    .isInstanceOf(UserNotFoundException.class);
            then(getUserUseCase).should(never()).execute(any());
            then(knockFacade).should(never()).checkVisitAccess(any(), any());
        }
    }

    @Nested
    @DisplayName("방 조회수")
    class VisitCount {

        private Users targetWithRoom() {
            Room room = Room.empty();
            Users target = Users.builder().id(targetUserId).name("홍길동").build();
            target.setRelationShip(room);
            return target;
        }

        @Test
        @DisplayName("들어온 방문자를 그날 한 행으로 기록한다")
        void recordsVisitorEntry() {
            givenTargetPermission(VisitPermission.OPEN_TO_ALL);
            given(getUserUseCase.execute(targetUserId)).willReturn(targetWithRoom());

            roomFacade.findVisitableRoom(targetUserId, viewerUserId);

            then(roomVisitRepository)
                    .should()
                    .recordVisit(any(), any(), eq(targetUserId), eq(viewerUserId), any(LocalDate.class));
        }

        @Test
        @DisplayName("주인이 자기 방을 열어도 세지 않는다")
        void skipsOwnersOwnEntry() {
            givenTargetPermission(VisitPermission.PRIVATE_ONLY);
            given(getUserUseCase.execute(targetUserId)).willReturn(targetWithRoom());

            roomFacade.findVisitableRoom(targetUserId, targetUserId);

            then(roomVisitRepository).should(never()).recordVisit(any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("권한에 막힌 요청은 세지 않는다")
        void skipsForbiddenEntry() {
            givenTargetPermission(VisitPermission.PRIVATE_ONLY);
            given(knockFacade.checkVisitAccess(viewerUserId, targetUserId)).willReturn(new VisitAccess(false, 0L));

            assertThatThrownBy(() -> roomFacade.findVisitableRoom(targetUserId, viewerUserId))
                    .isInstanceOf(RoomEntryForbiddenException.class);

            then(roomVisitRepository).should(never()).recordVisit(any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("조회수는 KST 기준 오늘 날짜로 센다")
        void countsWithSeoulToday() {
            RoomVisitCount visitCount = new RoomVisitCount(3L, 128L);
            given(roomVisitRepository.countVisits(targetUserId, LocalDate.now(RoomVisit.VISIT_ZONE)))
                    .willReturn(visitCount);

            assertThat(roomFacade.countVisits(targetUserId)).isEqualTo(visitCount);
        }
    }
}
