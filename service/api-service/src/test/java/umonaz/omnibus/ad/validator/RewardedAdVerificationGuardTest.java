package umonaz.omnibus.ad.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.exception.RewardTransactionAdMismatchException;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.exception.RewardTransactionNotOwnedException;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("RewardedAdVerificationGuard — 전단지 삭제 자격 확인")
class RewardedAdVerificationGuardTest {

    private static final String TRANSACTION_ID = "ssv-transaction-1";

    private RewardedAdVerificationLoader loader;
    private Users viewer;
    private UUID doorAdId;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        loader = mock(RewardedAdVerificationLoader.class);
        viewer = Users.builder().id(UUID.randomUUID()).name("시청자").build();
        doorAdId = UUID.randomUUID();
        now = LocalDateTime.of(2026, 9, 6, 12, 0);
    }

    private RewardedAdVerificationGuard guard(final boolean ssvRequired) {
        return new RewardedAdVerificationGuard(loader, ssvRequired);
    }

    private RewardedAdVerification verification() {
        return RewardedAdVerification.builder()
                .id(UUID.randomUUID())
                .transactionId(TRANSACTION_ID)
                .loginUser(viewer)
                .doorAdId(doorAdId)
                .signatureVerified(Boolean.TRUE)
                .build();
    }

    @Nested
    @DisplayName("앱의 정상 흐름 — transaction_id 없이 온다")
    class WithoutTransactionId {

        @Test
        @DisplayName("사용자와 전단지로 리워드를 찾아 소비한다 — 앱은 transaction_id 를 알 수 없다")
        void rewardIsFoundByDoorAd() {
            given(loader.findForConsumeByDoorAd(viewer.getId(), doorAdId)).willReturn(Optional.of(verification()));

            RewardedAdVerification consumed = guard(true).validateAndConsume(doorAdId, viewer.getId(), null, now);

            assertThat(consumed.isConsumed()).isTrue();
            assertThat(consumed.getConsumedDoorAdId()).isEqualTo(doorAdId);
        }

        @Test
        @DisplayName("빈 문자열도 값이 없는 것으로 본다")
        void blankTransactionIdFallsBackToLookup() {
            given(loader.findForConsumeByDoorAd(viewer.getId(), doorAdId)).willReturn(Optional.of(verification()));

            assertThat(guard(true).validateAndConsume(doorAdId, viewer.getId(), "  ", now))
                    .isNotNull();

            verify(loader, never()).loadForConsumeByTransactionId(anyString());
        }

        @Test
        @DisplayName("쓸 리워드가 없으면 AD-006 이다 — 콜백이 아직 안 왔거나 광고를 보지 않았다")
        void noUsableRewardIsNotFound() {
            given(loader.findForConsumeByDoorAd(any(), any())).willReturn(Optional.empty());

            RewardedAdVerificationGuard guard = guard(true);
            UUID viewerId = viewer.getId();

            assertThatThrownBy(() -> guard.validateAndConsume(doorAdId, viewerId, null, now))
                    .isInstanceOf(RewardTransactionNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("transaction_id 를 지목한 경우 — 서버 점검·테스트 경로")
    class WithTransactionId {

        @Test
        @DisplayName("지목한 리워드를 그대로 쓴다 — 사용자·전단지로 다시 찾지 않는다")
        void namedRewardIsConsumed() {
            given(loader.loadForConsumeByTransactionId(TRANSACTION_ID)).willReturn(verification());

            RewardedAdVerification consumed =
                    guard(true).validateAndConsume(doorAdId, viewer.getId(), TRANSACTION_ID, now);

            assertThat(consumed.isConsumed()).isTrue();
            verify(loader, never()).findForConsumeByDoorAd(any(), any());
        }

        @Test
        @DisplayName("아직 도착하지 않은 콜백은 AD-006 이다")
        void unknownTransactionIsNotFound() {
            willThrow(new RewardTransactionNotFoundException())
                    .given(loader)
                    .loadForConsumeByTransactionId(anyString());

            RewardedAdVerificationGuard guard = guard(true);
            UUID viewerId = viewer.getId();

            assertThatThrownBy(() -> guard.validateAndConsume(doorAdId, viewerId, TRANSACTION_ID, now))
                    .isInstanceOf(RewardTransactionNotFoundException.class);
        }

        @Test
        @DisplayName("남의 리워드로는 지울 수 없다")
        void otherUsersRewardIsRejected() {
            given(loader.loadForConsumeByTransactionId(TRANSACTION_ID)).willReturn(verification());

            RewardedAdVerificationGuard guard = guard(true);
            UUID stranger = UUID.randomUUID();

            assertThatThrownBy(() -> guard.validateAndConsume(doorAdId, stranger, TRANSACTION_ID, now))
                    .isInstanceOf(RewardTransactionNotOwnedException.class);
        }

        @Test
        @DisplayName("광고를 띄울 때 지목한 전단지가 아니면 지울 수 없다")
        void otherDoorAdIsRejected() {
            given(loader.loadForConsumeByTransactionId(TRANSACTION_ID)).willReturn(verification());

            RewardedAdVerificationGuard guard = guard(true);
            UUID viewerId = viewer.getId();
            UUID otherAdId = UUID.randomUUID();

            assertThatThrownBy(() -> guard.validateAndConsume(otherAdId, viewerId, TRANSACTION_ID, now))
                    .isInstanceOf(RewardTransactionAdMismatchException.class);
        }

        @Test
        @DisplayName("앞뒤 공백은 다듬어서 찾는다")
        void transactionIdIsTrimmed() {
            given(loader.loadForConsumeByTransactionId(TRANSACTION_ID)).willReturn(verification());

            assertThat(guard(true).validateAndConsume(doorAdId, viewer.getId(), "  " + TRANSACTION_ID + " ", now))
                    .isNotNull();
        }
    }

    @Nested
    @DisplayName("검증을 끈 환경 (local·dev)")
    class SsvOptional {

        @Test
        @DisplayName("쓸 리워드가 없어도 통과한다 — AdMob 없이 개발할 수 있어야 한다")
        void missingRewardPasses() {
            given(loader.findForConsumeByDoorAd(any(), any())).willReturn(Optional.empty());

            assertThat(guard(false).validateAndConsume(doorAdId, viewer.getId(), null, now))
                    .isNull();
        }

        @Test
        @DisplayName("쓸 리워드가 있으면 그대로 소비한다 — 스테이징이 실제 흐름을 확인할 수 있어야 한다")
        void presentRewardIsStillConsumed() {
            given(loader.findForConsumeByDoorAd(viewer.getId(), doorAdId)).willReturn(Optional.of(verification()));

            RewardedAdVerification consumed = guard(false).validateAndConsume(doorAdId, viewer.getId(), null, now);

            assertThat(consumed.isConsumed()).isTrue();
        }

        @Test
        @DisplayName("지목한 값이 오면 남의 리워드는 여전히 막는다")
        void namedButInvalidTransactionIsStillRejected() {
            given(loader.loadForConsumeByTransactionId(TRANSACTION_ID)).willReturn(verification());

            RewardedAdVerificationGuard guard = guard(false);
            UUID stranger = UUID.randomUUID();

            assertThatThrownBy(() -> guard.validateAndConsume(doorAdId, stranger, TRANSACTION_ID, now))
                    .isInstanceOf(RewardTransactionNotOwnedException.class);
        }
    }
}
