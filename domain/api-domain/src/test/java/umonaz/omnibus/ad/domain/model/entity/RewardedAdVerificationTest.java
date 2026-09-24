package umonaz.omnibus.ad.domain.model.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.exception.RewardSignatureNotVerifiedException;
import umonaz.omnibus.ad.exception.RewardTransactionAdMismatchException;
import umonaz.omnibus.ad.exception.RewardTransactionAlreadyUsedException;
import umonaz.omnibus.ad.exception.RewardTransactionNotOwnedException;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("RewardedAdVerification — 보상형 광고 리워드 소비")
class RewardedAdVerificationTest {

    private Users owner;
    private UUID doorAdId;
    private UUID targetUserId;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        owner = Users.builder().id(UUID.randomUUID()).name("시청자").build();
        doorAdId = UUID.randomUUID();
        targetUserId = UUID.randomUUID();
        now = LocalDateTime.of(2026, 9, 6, 12, 0);
    }

    private RewardedAdVerification.RewardedAdVerificationBuilder reward() {
        return RewardedAdVerification.builder()
                .id(UUID.randomUUID())
                .transactionId("ssv-transaction-1")
                .loginUser(owner)
                .signatureVerified(Boolean.TRUE);
    }

    private RewardedAdVerification verification() {
        return reward().purchaseType(RewardPurchaseType.DOOR_AD_DELETE)
                .doorAdId(doorAdId)
                .build();
    }

    @Nested
    @DisplayName("전단지 삭제 — 기존 규칙이 그대로 선다")
    class DoorAdDelete {

        @Test
        @DisplayName("본인이 지목된 전단지를 지우면 소비된다")
        void consumesForOwnAd() {
            RewardedAdVerification verification = verification();

            verification.consumeBy(owner.getId(), RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now);

            assertThat(verification.isConsumed()).isTrue();
            assertThat(verification.getConsumedAt()).isEqualTo(now);
            assertThat(verification.getConsumedDoorAdId()).isEqualTo(doorAdId);
        }

        @Test
        @DisplayName("같은 리워드로 두 번 지울 수 없다 — 광고 1회에 전단지 1장이다")
        void secondConsumeFails() {
            RewardedAdVerification verification = verification();
            verification.consumeBy(owner.getId(), RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now);

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now))
                    .isInstanceOf(RewardTransactionAlreadyUsedException.class);
        }

        @Test
        @DisplayName("광고를 띄울 때 지목한 전단지가 아니면 쓸 수 없다")
        void otherDoorAdCannotConsume() {
            RewardedAdVerification verification = verification();

            UUID ownerId = owner.getId();
            UUID otherAdId = UUID.randomUUID();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, RewardPurchaseType.DOOR_AD_DELETE, otherAdId, now))
                    .isInstanceOf(RewardTransactionAdMismatchException.class);
        }

        @Test
        @DisplayName("custom_data 에 전단지가 없던 기록은 어느 전단지에도 쓸 수 없다")
        void missingDoorAdIdCannotConsume() {
            RewardedAdVerification verification =
                    verification().toBuilder().doorAdId(null).build();

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now))
                    .isInstanceOf(RewardTransactionAdMismatchException.class);
        }
    }

    @Nested
    @DisplayName("기능 구분 — 리워드는 산 기능에만 쓰인다")
    class PurchaseTypeMatters {

        @Test
        @DisplayName("전단지 리워드로 노크를 보낼 수 없다 — 광고 단가가 다른 unit 을 나눈 의미가 사라진다")
        void doorAdRewardCannotPayForKnock() {
            RewardedAdVerification verification = verification();

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, RewardPurchaseType.KNOCK, targetUserId, now))
                    .isInstanceOf(RewardTransactionAdMismatchException.class);
        }

        @Test
        @DisplayName("custom_data 가 깨져 기능을 못 읽은 기록은 어느 기능에도 쓸 수 없다")
        void unknownPurchaseTypeCannotConsume() {
            RewardedAdVerification verification =
                    reward().purchaseType(null).doorAdId(doorAdId).build();

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now))
                    .isInstanceOf(RewardTransactionAdMismatchException.class);
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(RewardPurchaseType.class)
        @DisplayName("모든 기능이 자기 리워드를 자기 대상에 소비한다")
        void everyTypeConsumesItsOwnReward(final RewardPurchaseType purchaseType) {
            final UUID context = context(purchaseType);
            RewardedAdVerification verification = reward().purchaseType(purchaseType)
                    .doorAdId(purchaseType.bindsToDoorAd() ? context : null)
                    .targetUserId(purchaseType.bindsToTargetUser() ? context : null)
                    .build();

            verification.consumeBy(owner.getId(), purchaseType, context, now);

            assertThat(verification.isConsumed()).isTrue();
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(
                value = RewardPurchaseType.class,
                names = {"POSTIT_ATTACH", "KNOCK", "DOODLE"})
        @DisplayName("상대에 묶인 리워드는 다른 상대에게 쓸 수 없다 — A 의 문 앞에서 본 광고로 B 에게 쓸 수 없다")
        void targetBoundRewardCannotCrossUsers(final RewardPurchaseType purchaseType) {
            RewardedAdVerification verification = reward().purchaseType(purchaseType)
                    .targetUserId(targetUserId)
                    .build();

            UUID ownerId = owner.getId();
            UUID other = UUID.randomUUID();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, purchaseType, other, now))
                    .isInstanceOf(RewardTransactionAdMismatchException.class);
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(
                value = RewardPurchaseType.class,
                names = {"POSTIT_OWNER_ONLY", "PAID_ERASER"})
        @DisplayName("대상이 없는 기능은 상대를 묻지 않는다 — 살 때 어디에 쓸지가 정해지지 않는다")
        void contextFreeTypesIgnoreTarget(final RewardPurchaseType purchaseType) {
            RewardedAdVerification verification =
                    reward().purchaseType(purchaseType).build();

            verification.consumeBy(owner.getId(), purchaseType, null, now);

            assertThat(verification.isConsumed()).isTrue();
            assertThat(verification.getConsumedDoorAdId()).isNull();
        }

        private UUID context(final RewardPurchaseType purchaseType) {
            if (purchaseType.bindsToDoorAd()) {
                return doorAdId;
            }
            return purchaseType.bindsToTargetUser() ? targetUserId : null;
        }
    }

    @Nested
    @DisplayName("판정 순서")
    class CheckOrder {

        @Test
        @DisplayName("남의 리워드는 이미 쓰였는지 알려 주지 않고 403 이다")
        void ownershipIsCheckedBeforeConsumption() {
            RewardedAdVerification verification = verification();
            verification.consumeBy(owner.getId(), RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now);

            UUID stranger = UUID.randomUUID();
            assertThatThrownBy(() -> verification.consumeBy(stranger, RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now))
                    .isInstanceOf(RewardTransactionNotOwnedException.class);
        }

        @Test
        @DisplayName("사용자를 잇지 못한 기록은 아무도 쓸 수 없다")
        void unresolvedUserCannotConsume() {
            RewardedAdVerification verification =
                    verification().toBuilder().loginUser(null).build();

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now))
                    .isInstanceOf(RewardTransactionNotOwnedException.class);
        }

        @Test
        @DisplayName("서명이 검증되지 않은 기록은 본인 것이어도 쓸 수 없다")
        void unverifiedSignatureCannotConsume() {
            RewardedAdVerification verification =
                    verification().toBuilder().signatureVerified(Boolean.FALSE).build();

            UUID ownerId = owner.getId();
            assertThatThrownBy(() -> verification.consumeBy(ownerId, RewardPurchaseType.DOOR_AD_DELETE, doorAdId, now))
                    .isInstanceOf(RewardSignatureNotVerifiedException.class);
        }
    }
}
