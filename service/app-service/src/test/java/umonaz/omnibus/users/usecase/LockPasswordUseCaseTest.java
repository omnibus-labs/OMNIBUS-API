package umonaz.omnibus.users.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.LockPasswordAlreadyRegisteredException;
import umonaz.omnibus.users.exception.LockPasswordMismatchException;
import umonaz.omnibus.users.port.out.LockPasswordLoader;
import umonaz.omnibus.users.port.out.LockPasswordSaver;
import umonaz.omnibus.users.port.out.UserLoader;

@DisplayName("잠금 비밀번호 UseCase")
class LockPasswordUseCaseTest {

    private final UUID userId = UUID.randomUUID();

    private UserLoader userLoader;
    private LockPasswordLoader lockPasswordLoader;
    private LockPasswordSaver lockPasswordSaver;

    @BeforeEach
    void setUp() {
        userLoader = mock(UserLoader.class);
        lockPasswordLoader = mock(LockPasswordLoader.class);
        lockPasswordSaver = mock(LockPasswordSaver.class);
    }

    @Nested
    @DisplayName("RegisterLockPasswordUseCase — 최초 설정")
    class Register {

        @Test
        @DisplayName("설정하지 않은 사용자면 본인 계정에 묶어 저장한다")
        void 본인_계정에_저장한다() {
            Users user = Users.builder().id(userId).build();
            given(lockPasswordLoader.existsByUserId(userId)).willReturn(false);
            given(userLoader.loadById(userId)).willReturn(user);

            new RegisterLockPasswordUseCase(userLoader, lockPasswordLoader, lockPasswordSaver).register(userId, "1234");

            ArgumentCaptor<UserLockPassword> saved = ArgumentCaptor.forClass(UserLockPassword.class);
            then(lockPasswordSaver).should().register(saved.capture());
            assertThat(saved.getValue().getUser()).isSameAs(user);
        }

        @Test
        @DisplayName("이미 설정한 사용자면 저장하지 않고 거부한다")
        void 이미_설정했으면_거부한다() {
            given(lockPasswordLoader.existsByUserId(userId)).willReturn(true);

            assertThatThrownBy(() -> new RegisterLockPasswordUseCase(userLoader, lockPasswordLoader, lockPasswordSaver)
                            .register(userId, "1234"))
                    .isInstanceOf(LockPasswordAlreadyRegisteredException.class);
            then(lockPasswordSaver).should(never()).register(any());
        }
    }

    @Nested
    @DisplayName("VerifyLockPasswordUseCase — 잠금 해제")
    class Verify {

        @Test
        @DisplayName("본인 행을 잠그고 가져와 검증한다")
        void 본인_행을_잠그고_검증한다() {
            given(lockPasswordLoader.loadForUpdateByUserId(userId))
                    .willReturn(UserLockPassword.register(Users.builder().build(), "1234"));

            assertThatThrownBy(() -> new VerifyLockPasswordUseCase(lockPasswordLoader).verify(userId, "0000"))
                    .isInstanceOf(LockPasswordMismatchException.class);
        }
    }
}
