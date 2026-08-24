package umonaz.omnibus.userblock.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.userblock.exception.SelfUserBlockException;
import umonaz.omnibus.userblock.projection.BlockedUser;
import umonaz.omnibus.userblock.rdb.entity.UserBlock;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserBlockFacade")
class UserBlockFacadeTest {

    @Mock
    private UserBlockRepository userBlockRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserBlockFacade userBlockFacade;

    private final UUID blockerUserId = UUID.randomUUID();
    private final UUID blockedUserId = UUID.randomUUID();

    private Users blockedUser() {
        return Users.builder()
                .id(blockedUserId)
                .name("김차단")
                .userCode("APPLE-0042")
                .build();
    }

    @Nested
    @DisplayName("차단 등록")
    class Block {

        @Test
        @DisplayName("처음 차단하면 차단 관계를 저장한다")
        void savesNewBlock() {
            given(userRepository.findWithDoorById(blockedUserId)).willReturn(Optional.of(blockedUser()));
            given(userBlockRepository.existsByBlockerIdAndBlockedId(blockerUserId, blockedUserId))
                    .willReturn(false);
            given(userRepository.getReferenceById(blockerUserId))
                    .willReturn(Users.builder().id(blockerUserId).build());

            BlockedUser blocked = userBlockFacade.block(blockerUserId, blockedUserId);

            assertThat(blocked.userId()).isEqualTo(blockedUserId);
            assertThat(blocked.name()).isEqualTo("김차단");
            assertThat(blocked.profileImageUrl()).isNull();
            then(userBlockRepository).should().save(any(UserBlock.class));
        }

        @Test
        @DisplayName("이미 차단한 상대는 다시 저장하지 않고 같은 응답을 돌려준다")
        void isIdempotent() {
            given(userRepository.findWithDoorById(blockedUserId)).willReturn(Optional.of(blockedUser()));
            given(userBlockRepository.existsByBlockerIdAndBlockedId(blockerUserId, blockedUserId))
                    .willReturn(true);

            BlockedUser blocked = userBlockFacade.block(blockerUserId, blockedUserId);

            assertThat(blocked.userId()).isEqualTo(blockedUserId);
            then(userBlockRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("자기 자신은 차단할 수 없다")
        void rejectsSelfBlock() {
            assertThatThrownBy(() -> userBlockFacade.block(blockerUserId, blockerUserId))
                    .isInstanceOf(SelfUserBlockException.class);

            then(userRepository).shouldHaveNoInteractions();
            then(userBlockRepository).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("없는 사용자는 차단할 수 없다")
        void rejectsUnknownUser() {
            given(userRepository.findWithDoorById(blockedUserId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> userBlockFacade.block(blockerUserId, blockedUserId))
                    .isInstanceOf(UserNotFoundException.class);

            then(userBlockRepository).should(never()).save(any());
        }
    }

    @Nested
    @DisplayName("차단 해제")
    class Unblock {

        @Test
        @DisplayName("차단 관계가 없어도 실패하지 않는다")
        void isIdempotent() {
            given(userBlockRepository.deleteByBlockerIdAndBlockedId(blockerUserId, blockedUserId))
                    .willReturn(0L);

            userBlockFacade.unblock(blockerUserId, blockedUserId);

            then(userBlockRepository).should().deleteByBlockerIdAndBlockedId(blockerUserId, blockedUserId);
        }
    }

    @Nested
    @DisplayName("차단 목록 조회")
    class FindBlockedUsers {

        @Test
        @DisplayName("차단당한 사용자만 뽑아 내려준다")
        void mapsBlockedSide() {
            given(userBlockRepository.findAllByBlockerId(blockerUserId))
                    .willReturn(List.of(UserBlock.of(
                            Users.builder().id(blockerUserId).name("나").build(), blockedUser())));

            List<BlockedUser> blockedUsers = userBlockFacade.findBlockedUsers(blockerUserId);

            assertThat(blockedUsers).extracting(BlockedUser::userId).containsExactly(blockedUserId);
            assertThat(blockedUsers).extracting(BlockedUser::name).containsExactly("김차단");
        }
    }
}
