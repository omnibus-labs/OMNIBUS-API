package umonaz.omnibus.users.domain.model.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;
import umonaz.omnibus.users.exception.LockPasswordAttemptsExceededException;
import umonaz.omnibus.users.exception.LockPasswordMismatchException;

@DisplayName("UserLockPassword — 앱 잠금 비밀번호")
class UserLockPasswordTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 10, 19, 12, 0);

    private final Users user = Users.builder().build();

    @Nested
    @DisplayName("설정")
    class Register {

        @Test
        @DisplayName("평문이 아닌 해시로 저장한다")
        void 해시로_저장한다() {
            UserLockPassword lockPassword = UserLockPassword.register(user, "1234");

            String hash = (String) ReflectionTestUtils.getField(lockPassword, "passwordHash");
            assertThat(hash).startsWith("{bcrypt}").doesNotContain("1234");
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "123", "12345", "12a4", "１２３４"})
        @DisplayName("숫자 4자리가 아니면 받지 않는다")
        void 숫자_4자리만_받는다(final String rawPassword) {
            assertThatThrownBy(() -> UserLockPassword.register(user, rawPassword))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("잠금 해제")
    class Verify {

        @Test
        @DisplayName("맞으면 통과하고 실패 횟수를 지운다")
        void 맞으면_실패_횟수를_지운다() {
            UserLockPassword lockPassword = UserLockPassword.register(user, "1234");
            failTimes(lockPassword, 3);

            assertThatCode(() -> lockPassword.verify("1234", NOW)).doesNotThrowAnyException();
            assertThat(lockPassword.getFailedAttempts()).isZero();
        }

        @Test
        @DisplayName("틀리면 불일치로 거부하고 실패를 센다")
        void 틀리면_실패를_센다() {
            UserLockPassword lockPassword = UserLockPassword.register(user, "1234");

            assertThatThrownBy(() -> lockPassword.verify("0000", NOW))
                    .isInstanceOf(LockPasswordMismatchException.class);
            assertThat(lockPassword.getFailedAttempts()).isEqualTo(1);
        }

        @Test
        @DisplayName("연속 5번째 실패에서 잠그고, 잠긴 동안은 맞는 비밀번호도 거부한다")
        void 연속_5회_실패하면_잠근다() {
            UserLockPassword lockPassword = UserLockPassword.register(user, "1234");
            failTimes(lockPassword, UserLockPassword.MAX_FAILED_ATTEMPTS - 1);

            assertThatThrownBy(() -> lockPassword.verify("0000", NOW))
                    .isInstanceOf(LockPasswordAttemptsExceededException.class);
            assertThatThrownBy(() -> lockPassword.verify("1234", NOW.plusMinutes(4)))
                    .isInstanceOf(LockPasswordAttemptsExceededException.class);
        }

        @Test
        @DisplayName("잠금 시간이 지나면 다시 시도할 수 있다")
        void 잠금이_풀리면_다시_시도한다() {
            UserLockPassword lockPassword = UserLockPassword.register(user, "1234");
            failTimes(lockPassword, UserLockPassword.MAX_FAILED_ATTEMPTS);

            LocalDateTime afterLock = NOW.plus(UserLockPassword.LOCK_DURATION);
            assertThatCode(() -> lockPassword.verify("1234", afterLock)).doesNotThrowAnyException();
            assertThat(lockPassword.isLocked(afterLock)).isFalse();
        }
    }

    @Nested
    @DisplayName("변경")
    class Change {

        @Test
        @DisplayName("현재 비밀번호가 맞으면 새 비밀번호로만 통과한다")
        void 새_비밀번호로_바뀐다() {
            UserLockPassword lockPassword = UserLockPassword.register(user, "1234");

            lockPassword.change("1234", "5678", NOW);

            assertThatCode(() -> lockPassword.verify("5678", NOW)).doesNotThrowAnyException();
            assertThatThrownBy(() -> lockPassword.verify("1234", NOW))
                    .isInstanceOf(LockPasswordMismatchException.class);
        }

        @Test
        @DisplayName("현재 비밀번호가 틀리면 바꾸지 않고 실패를 센다")
        void 틀리면_바꾸지_않는다() {
            UserLockPassword lockPassword = UserLockPassword.register(user, "1234");

            assertThatThrownBy(() -> lockPassword.change("0000", "5678", NOW))
                    .isInstanceOf(LockPasswordMismatchException.class);
            assertThat(lockPassword.getFailedAttempts()).isEqualTo(1);
            assertThatCode(() -> lockPassword.verify("1234", NOW)).doesNotThrowAnyException();
        }
    }

    private static void failTimes(final UserLockPassword lockPassword, final int times) {
        IntStream.range(0, times).forEach(i -> {
            try {
                lockPassword.verify("0000", NOW);
            } catch (LockPasswordMismatchException | LockPasswordAttemptsExceededException ignored) {
                // 실패를 쌓는 것이 목적이다
            }
        });
    }
}
