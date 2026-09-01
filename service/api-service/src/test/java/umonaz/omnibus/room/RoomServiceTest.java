package umonaz.omnibus.room;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.interior.usecase.GetInteriorUseCase;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.users.usecase.GetUserForRoomUseCase;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoomService")
class RoomServiceTest {

    @Mock
    private GetUserForRoomUseCase getUserUseCase;

    @Mock
    private GetInteriorUseCase getInteriorUseCase;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RoomService roomService;

    private final UUID userId = UUID.randomUUID();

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
            Room room = roomOf(userId);
            given(getUserUseCase.execute(userId)).willReturn(room.getUser());

            roomService.patchRoom(
                    RoomCommand.builder()
                            .visitPermission(VisitPermission.PRIVATE_ONLY)
                            .build(),
                    userId);

            assertThat(room.getVisitPermission()).isEqualTo(VisitPermission.PRIVATE_ONLY);
        }

        @Test
        @DisplayName("권한을 보내지 않으면 기존 값을 유지한다")
        void keepsPermissionWhenAbsent() {
            Room room = roomOf(userId);
            room.changeVisitPermission(VisitPermission.INYEON_ONLY);
            given(getUserUseCase.execute(userId)).willReturn(room.getUser());

            roomService.patchRoom(RoomCommand.builder().build(), userId);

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
    @DisplayName("방 조회")
    class FindMyRoomOrDefault {

        @Test
        @DisplayName("방이 있으면 그대로 돌려준다")
        void returnsExistingRoom() {
            Room room = Room.empty();
            Users user = Users.builder().id(userId).build();
            user.setRelationShip(room);
            given(getUserUseCase.execute(userId)).willReturn(user);

            assertThat(roomService.findMyRoomOrDefault(userId)).isSameAs(room);
        }

        @Test
        @DisplayName("방이 없으면 빈 방을 만들어 저장한다")
        void createsRoomWhenAbsent() {
            Users user = Users.builder().id(userId).build();
            given(getUserUseCase.execute(userId)).willReturn(user);
            given(userRepository.save(user)).willReturn(user);

            assertThat(roomService.findMyRoomOrDefault(userId)).isSameAs(user.getRoom());
            assertThat(user.getRoom()).isNotNull();
        }
    }
}
