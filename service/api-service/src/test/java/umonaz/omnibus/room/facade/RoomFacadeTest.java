package umonaz.omnibus.room.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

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
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.room.projection.RoomEntry;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.repository.RoomRepository;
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
    private RelationLoader relationLoader;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoomRepository roomRepository;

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
        @DisplayName("방을 아직 만들지 않은 사용자는 모두 개방으로 본다")
        void missingRoomFallsBackToOpen() {
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(roomRepository.findVisitPermissionByUserId(targetUserId)).willReturn(Optional.empty());

            assertThat(roomFacade.checkEntry(targetUserId, viewerUserId).canEnter())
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
        @DisplayName("새로 만든 방은 모두 개방으로 시작한다")
        void newRoomDefaultsToOpen() {
            assertThat(Room.empty().getVisitPermission()).isEqualTo(VisitPermission.OPEN_TO_ALL);
        }
    }
}
