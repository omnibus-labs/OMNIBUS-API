package umonaz.omnibus.api.users.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotInvalidException;
import umonaz.omnibus.users.port.out.UserDeleter;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.usecase.DeleteUserUseCase;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteUserUseCase")
class DeleteUserUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private UserDeleter userDeleter;

    @InjectMocks
    private DeleteUserUseCase deleteUserUseCase;

    @Nested
    @DisplayName("withdraw — 회원 탈퇴")
    class Withdraw {

        @Test
        @DisplayName("유효한 사용자 ID로 탈퇴 시 유저 로드 후 삭제 수행")
        void withdraw_validUser_loadsAndDeletes() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder().id(userId).build();
            given(userLoader.loadWithDoorById(userId)).willReturn(user);

            deleteUserUseCase.withdraw(userId);

            then(userLoader).should().loadWithDoorById(userId);
            then(userDeleter).should().execute(user);
        }

        @Test
        @DisplayName("존재하지 않는 사용자 탈퇴 시 UserNotInvalidException 전파")
        void withdraw_userNotFound_propagatesException() {
            UUID userId = UUID.randomUUID();
            given(userLoader.loadWithDoorById(userId))
                    .willThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."));

            assertThatThrownBy(() -> deleteUserUseCase.withdraw(userId))
                    .isInstanceOf(UserNotInvalidException.class);

            then(userDeleter).shouldHaveNoInteractions();
        }
    }
}
