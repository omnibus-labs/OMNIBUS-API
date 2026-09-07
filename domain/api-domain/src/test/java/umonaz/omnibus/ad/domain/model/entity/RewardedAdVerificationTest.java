package umonaz.omnibus.ad.domain.model.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.exception.RewardSignatureNotVerifiedException;
import umonaz.omnibus.ad.exception.RewardTransactionAdMismatchException;
import umonaz.omnibus.ad.exception.RewardTransactionAlreadyUsedException;
import umonaz.omnibus.ad.exception.RewardTransactionNotOwnedException;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("RewardedAdVerification — 보상형 광고 리워드 소비")
class RewardedAdVerificationTest {

    private Users owner;
    private UUID doorAdId;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        owner = Users.builder().id(UUID.randomUUID()).name("시청자").build();
        doorAdId = UUID.randomUUID();
        now = LocalDateTime.of(2026, 9, 6, 12, 0);
    }

    private RewardedAdVerification verification() {
        return RewardedAdVerification.builder()
                .id(UUID.randomUUID())
                .transactionId("ssv-transaction-1")
                .loginUser(owner)
                .doorAdId(doorAdId)
                .signatureVerified(Boolean.TRUE)
                .build();
    }

    @Nested
    @DisplayName("소비")
    class Consume {

        @Test
        @DisplayName("본인이 지목된 전단지를 지우면 소비된다")
        void consumesForOwnAd() {
            RewardedAdVerification verification = verification();

            verification.consumeBy(owner.getId(), doorAdId, now);

            assertThat(verification.isConsumed()).isTrue();
            assertThat(verification.getConsumedAt()).isEqualTo(now);
            assertThat(verification.getConsumedDoorAdId()).isEqualTo(doorAdId);
        }

        @Test
        @DisplayName("같은 리워드로 두 번 지울 수 없다 — 광고 1회에 전단지 1장이다")
        void secondConsumeFails() {
            RewardedAdVerification verification = verification();
            verification.consumeBy(owner.getId(), doorAdId, now);

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, doorAdId, now))
                    .isInstanceOf(RewardTransactionAlreadyUsedException.class);
        }
    }

    @Nested
    @DisplayName("판정 순서")
    class CheckOrder {

        @Test
        @DisplayName("남의 리워드는 이미 쓰였는지 알려 주지 않고 403 이다")
        void ownershipIsCheckedBeforeConsumption() {
            RewardedAdVerification verification = verification();
            verification.consumeBy(owner.getId(), doorAdId, now);

            UUID stranger = UUID.randomUUID();
            assertThatThrownBy(() -> verification.consumeBy(stranger, doorAdId, now))
                    .isInstanceOf(RewardTransactionNotOwnedException.class);
        }

        @Test
        @DisplayName("사용자를 잇지 못한 기록은 아무도 쓸 수 없다")
        void unresolvedUserCannotConsume() {
            RewardedAdVerification verification =
                    verification().toBuilder().loginUser(null).build();

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, doorAdId, now))
                    .isInstanceOf(RewardTransactionNotOwnedException.class);
        }

        @Test
        @DisplayName("서명이 검증되지 않은 기록은 본인 것이어도 쓸 수 없다")
        void unverifiedSignatureCannotConsume() {
            RewardedAdVerification verification =
                    verification().toBuilder().signatureVerified(Boolean.FALSE).build();

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, doorAdId, now))
                    .isInstanceOf(RewardSignatureNotVerifiedException.class);
        }

        @Test
        @DisplayName("광고를 띄울 때 지목한 전단지가 아니면 쓸 수 없다")
        void otherDoorAdCannotConsume() {
            RewardedAdVerification verification = verification();

            UUID ownerId = owner.getId();
            UUID otherAdId = UUID.randomUUID();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, otherAdId, now))
                    .isInstanceOf(RewardTransactionAdMismatchException.class);
        }

        @Test
        @DisplayName("custom_data 에 전단지가 없던 기록은 어느 전단지에도 쓸 수 없다")
        void missingDoorAdIdCannotConsume() {
            RewardedAdVerification verification =
                    verification().toBuilder().doorAdId(null).build();

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, doorAdId, now))
                    .isInstanceOf(RewardTransactionAdMismatchException.class);
        }
    }
}
