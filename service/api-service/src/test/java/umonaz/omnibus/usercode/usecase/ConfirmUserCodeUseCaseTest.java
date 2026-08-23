package umonaz.omnibus.usercode.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.exception.HoldMismatchException;
import umonaz.omnibus.usercode.exception.InvalidUserCodeException;
import umonaz.omnibus.usercode.exception.UserCodeAlreadyAssignedException;
import umonaz.omnibus.usercode.exception.UserCodeTakenException;
import umonaz.omnibus.usercode.port.out.UserCodeSaver;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConfirmUserCodeUseCase")
class ConfirmUserCodeUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private UserCodeSaver userCodeSaver;

    @InjectMocks
    private ConfirmUserCodeUseCase confirmUserCodeUseCase;

    private final UUID userId = UUID.randomUUID();

    private UserCodeHold holdOf(final UUID ownerId, final String userCode) {
        return UserCodeHold.builder()
                .holdId(UUID.randomUUID())
                .userId(ownerId)
                .userCode(UserCode.parse(userCode))
                .expiresAt(OffsetDateTime.now().plus(UserCodeHold.TTL))
                .build();
    }

    private void givenUserWithoutUserCode() {
        given(userLoader.loadById(userId)).willReturn(Users.builder().id(userId).build());
    }

    @Nested
    @DisplayName("confirm — 고유번호 확정")
    class Confirm {

        @Test
        @DisplayName("예약과 일치하면 사용자에게 고유번호를 저장한다")
        void confirm_assignsUserCode() {
            givenUserWithoutUserCode();

            Users confirmed = confirmUserCodeUseCase.confirm(userId, holdOf(userId, "APPLE-1832"), "APPLE-1832");

            assertThat(confirmed.getUserCode()).isEqualTo("APPLE-1832");
            then(userCodeSaver).should().flushAssignment();
        }

        @Test
        @DisplayName("소문자로 보내도 대문자로 정규화해 저장한다")
        void confirm_normalizesPrefix() {
            givenUserWithoutUserCode();

            Users confirmed = confirmUserCodeUseCase.confirm(userId, holdOf(userId, "APPLE-1832"), "apple-1832");

            assertThat(confirmed.getUserCode()).isEqualTo("APPLE-1832");
        }

        @Test
        @DisplayName("다른 사용자의 예약으로 확정하려 하면 HOLD_MISMATCH")
        void confirm_throwsWhenHoldBelongsToAnotherUser() {
            UserCodeHold othersHold = holdOf(UUID.randomUUID(), "APPLE-1832");

            assertThatThrownBy(() -> confirmUserCodeUseCase.confirm(userId, othersHold, "APPLE-1832"))
                    .isInstanceOf(HoldMismatchException.class);
            then(userLoader).should(never()).loadById(any());
        }

        @Test
        @DisplayName("예약된 번호와 다른 번호를 확정하려 하면 HOLD_MISMATCH")
        void confirm_throwsWhenUserCodeDiffersFromHold() {
            UserCodeHold hold = holdOf(userId, "APPLE-1832");

            assertThatThrownBy(() -> confirmUserCodeUseCase.confirm(userId, hold, "APPLE-0001"))
                    .isInstanceOf(HoldMismatchException.class);
            then(userLoader).should(never()).loadById(any());
        }

        @ParameterizedTest
        @ValueSource(strings = {"APPLE-42", "APPLE", "APPLE-0000", "APPLE_1832"})
        @DisplayName("형식이 어긋난 고유번호는 INVALID_USER_CODE")
        void confirm_throwsWhenUserCodeMalformed(final String malformed) {
            UserCodeHold hold = holdOf(userId, "APPLE-1832");

            assertThatThrownBy(() -> confirmUserCodeUseCase.confirm(userId, hold, malformed))
                    .isInstanceOf(InvalidUserCodeException.class);
        }

        @Test
        @DisplayName("이미 고유번호가 확정된 사용자는 USER_CODE_ALREADY_ASSIGNED")
        void confirm_throwsWhenAlreadyAssigned() {
            given(userLoader.loadById(userId))
                    .willReturn(
                            Users.builder().id(userId).userCode("BANANA-0007").build());
            UserCodeHold hold = holdOf(userId, "APPLE-1832");

            assertThatThrownBy(() -> confirmUserCodeUseCase.confirm(userId, hold, "APPLE-1832"))
                    .isInstanceOf(UserCodeAlreadyAssignedException.class);
            then(userCodeSaver).should(never()).flushAssignment();
        }

        @Test
        @DisplayName("확정 직전에 같은 번호를 뺏기면 USER_CODE_TAKEN 이 그대로 전파된다")
        void confirm_propagatesTakenOnUniqueViolation() {
            givenUserWithoutUserCode();
            willThrow(new UserCodeTakenException()).given(userCodeSaver).flushAssignment();
            UserCodeHold hold = holdOf(userId, "APPLE-1832");

            assertThatThrownBy(() -> confirmUserCodeUseCase.confirm(userId, hold, "APPLE-1832"))
                    .isInstanceOf(UserCodeTakenException.class);
        }
    }
}
