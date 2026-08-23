package umonaz.omnibus.usercode.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.usercode.domain.command.UserCodeConfirmCommand;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;
import umonaz.omnibus.usercode.exception.HoldExpiredException;
import umonaz.omnibus.usercode.exception.UserCodeTakenException;
import umonaz.omnibus.usercode.port.in.ConfirmUserCodeService;
import umonaz.omnibus.usercode.port.in.GetUserCodeAvailabilityService;
import umonaz.omnibus.usercode.port.in.PreviewUserCodeService;
import umonaz.omnibus.usercode.port.out.UserCodeHoldDeleter;
import umonaz.omnibus.usercode.port.out.UserCodeHoldLoader;
import umonaz.omnibus.users.domain.model.entity.Users;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserCodeFacade")
class UserCodeFacadeTest {

    @Mock
    private PreviewUserCodeService previewUserCodeService;

    @Mock
    private ConfirmUserCodeService confirmUserCodeService;

    @Mock
    private GetUserCodeAvailabilityService getUserCodeAvailabilityService;

    @Mock
    private UserCodeHoldLoader userCodeHoldLoader;

    @Mock
    private UserCodeHoldDeleter userCodeHoldDeleter;

    @InjectMocks
    private UserCodeFacade userCodeFacade;

    private final UUID userId = UUID.randomUUID();

    private UserCodeHold holdOf(final UUID ownerId) {
        return UserCodeHold.builder()
                .holdId(UUID.randomUUID())
                .userId(ownerId)
                .userCode(UserCode.parse("APPLE-1832"))
                .expiresAt(OffsetDateTime.now().plus(UserCodeHold.TTL))
                .build();
    }

    @Nested
    @DisplayName("previewUserCode — 이전 예약 해제")
    class Preview {

        private UserCodePreviewCommand command(final UUID previousHoldId) {
            return UserCodePreviewCommand.builder()
                    .prefix("APPLE")
                    .excludeSuffixes(Set.of())
                    .previousHoldId(previousHoldId)
                    .build();
        }

        @Test
        @DisplayName("직전 예약을 먼저 풀고 새 번호를 배정한다")
        void preview_releasesPreviousHoldFirst() {
            UserCodeHold previous = holdOf(userId);
            given(userCodeHoldLoader.loadById(previous.holdId())).willReturn(Optional.of(previous));
            given(previewUserCodeService.preview(any(), any()))
                    .willReturn(UserCodePreview.builder()
                            .hold(holdOf(userId))
                            .remainingCount(100)
                            .build());

            userCodeFacade.previewUserCode(userId, command(previous.holdId()));

            InOrder inOrder = Mockito.inOrder(userCodeHoldDeleter, previewUserCodeService);
            inOrder.verify(userCodeHoldDeleter).delete(previous);
            inOrder.verify(previewUserCodeService).preview(any(), any());
        }

        @Test
        @DisplayName("남의 예약 ID 를 보내도 그 예약을 풀어 주지 않는다")
        void preview_doesNotReleaseAnotherUsersHold() {
            UserCodeHold othersHold = holdOf(UUID.randomUUID());
            given(userCodeHoldLoader.loadById(othersHold.holdId())).willReturn(Optional.of(othersHold));
            given(previewUserCodeService.preview(any(), any()))
                    .willReturn(UserCodePreview.builder()
                            .hold(holdOf(userId))
                            .remainingCount(100)
                            .build());

            userCodeFacade.previewUserCode(userId, command(othersHold.holdId()));

            then(userCodeHoldDeleter).should(never()).delete(any());
        }

        @Test
        @DisplayName("holdId 를 보내지 않아도 사용자 인덱스로 직전 예약을 찾아 푼다")
        void preview_releasesIndexedHoldWithoutHoldId() {
            UserCodeHold previous = holdOf(userId);
            given(userCodeHoldLoader.loadByUserId(userId)).willReturn(Optional.of(previous));
            given(previewUserCodeService.preview(any(), any()))
                    .willReturn(UserCodePreview.builder()
                            .hold(holdOf(userId))
                            .remainingCount(100)
                            .build());

            userCodeFacade.previewUserCode(userId, command(null));

            then(userCodeHoldLoader).should(never()).loadById(any());
            then(userCodeHoldDeleter).should().delete(previous);
        }

        @Test
        @DisplayName("잡고 있는 예약이 없으면 해제 없이 바로 배정한다")
        void preview_skipsReleaseWhenNothingHeld() {
            given(previewUserCodeService.preview(any(), any()))
                    .willReturn(UserCodePreview.builder()
                            .hold(holdOf(userId))
                            .remainingCount(100)
                            .build());

            userCodeFacade.previewUserCode(userId, command(null));

            then(userCodeHoldLoader).should(never()).loadById(any());
            then(userCodeHoldDeleter).should(never()).delete(any());
        }

        @Test
        @DisplayName("이미 만료된 예약 ID 를 보내도 배정은 계속된다")
        void preview_ignoresExpiredPreviousHold() {
            UUID expiredHoldId = UUID.randomUUID();
            given(userCodeHoldLoader.loadById(expiredHoldId)).willReturn(Optional.empty());
            given(previewUserCodeService.preview(any(), any()))
                    .willReturn(UserCodePreview.builder()
                            .hold(holdOf(userId))
                            .remainingCount(100)
                            .build());

            assertThat(userCodeFacade.previewUserCode(userId, command(expiredHoldId)))
                    .isNotNull();
        }
    }

    @Nested
    @DisplayName("confirmUserCode — 예약 조회와 해제")
    class Confirm {

        private UserCodeConfirmCommand command(final UUID holdId) {
            return UserCodeConfirmCommand.builder()
                    .holdId(holdId)
                    .userCode("APPLE-1832")
                    .build();
        }

        @Test
        @DisplayName("확정에 성공하면 예약을 해제한다")
        void confirm_releasesHoldAfterSuccess() {
            UserCodeHold hold = holdOf(userId);
            given(userCodeHoldLoader.loadById(hold.holdId())).willReturn(Optional.of(hold));
            given(confirmUserCodeService.confirm(userId, hold, "APPLE-1832"))
                    .willReturn(
                            Users.builder().id(userId).userCode("APPLE-1832").build());

            Users confirmed = userCodeFacade.confirmUserCode(userId, command(hold.holdId()));

            assertThat(confirmed.getUserCode()).isEqualTo("APPLE-1832");
            then(userCodeHoldDeleter).should().delete(hold);
        }

        @Test
        @DisplayName("예약이 사라졌으면 HOLD_EXPIRED")
        void confirm_throwsWhenHoldMissing() {
            UUID holdId = UUID.randomUUID();
            given(userCodeHoldLoader.loadById(holdId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> userCodeFacade.confirmUserCode(userId, command(holdId)))
                    .isInstanceOf(HoldExpiredException.class);
            then(confirmUserCodeService).should(never()).confirm(any(), any(), any());
        }

        @Test
        @DisplayName("확정에 실패하면 예약을 해제하지 않는다 — TTL 로 자연 소멸시킨다")
        void confirm_keepsHoldOnFailure() {
            UserCodeHold hold = holdOf(userId);
            given(userCodeHoldLoader.loadById(hold.holdId())).willReturn(Optional.of(hold));
            willThrow(new UserCodeTakenException())
                    .given(confirmUserCodeService)
                    .confirm(userId, hold, "APPLE-1832");

            assertThatThrownBy(() -> userCodeFacade.confirmUserCode(userId, command(hold.holdId())))
                    .isInstanceOf(UserCodeTakenException.class);
            then(userCodeHoldDeleter).should(never()).delete(any());
        }
    }
}
