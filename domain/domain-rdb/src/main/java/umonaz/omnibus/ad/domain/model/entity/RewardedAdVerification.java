package umonaz.omnibus.ad.domain.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.exception.RewardSignatureNotVerifiedException;
import umonaz.omnibus.ad.exception.RewardTransactionAdMismatchException;
import umonaz.omnibus.ad.exception.RewardTransactionAlreadyUsedException;
import umonaz.omnibus.ad.exception.RewardTransactionNotOwnedException;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(
        name = "rewarded_ad_verification",
        schema = "omnibus",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_reward_verification_transaction",
                        columnNames = {"transaction_id"}))
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 20)
@Builder(toBuilder = true)
public class RewardedAdVerification extends BasicTime {

    public static final int MAX_TRANSACTION_ID_LENGTH = 100;

    public static final int MAX_CUSTOM_DATA_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reward_verification_id")
    private UUID id;

    @Column(name = "transaction_id", length = MAX_TRANSACTION_ID_LENGTH, nullable = false)
    private String transactionId;

    @Column(name = "ad_unit_id", length = 100)
    private String adUnitId;

    @Column(name = "reward_amount")
    private Integer rewardAmount;

    @Column(name = "reward_item", length = 100)
    private String rewardItem;

    @Column(name = "ssv_timestamp")
    private Long ssvTimestamp;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "login_user_id", referencedColumnName = "id")
    private Users loginUser;

    @Column(name = "custom_data", length = MAX_CUSTOM_DATA_LENGTH)
    private String customData;

    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_type", length = 30)
    private RewardPurchaseType purchaseType;

    @Column(name = "door_ad_id")
    private UUID doorAdId;

    @Column(name = "target_user_id")
    private UUID targetUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "delete_source", length = 20)
    private DeleteSource deleteSource;

    @Column(name = "signature_verified", nullable = false)
    @Builder.Default
    private Boolean signatureVerified = Boolean.FALSE;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    @Column(name = "consumed_door_ad_id")
    private UUID consumedDoorAdId;

    public boolean isConsumed() {
        return Objects.nonNull(consumedAt);
    }

    public boolean isSignatureVerified() {
        return Boolean.TRUE.equals(signatureVerified);
    }

    public boolean isOwnedBy(final UUID userId) {
        return Objects.nonNull(loginUser) && Objects.nonNull(userId) && userId.equals(loginUser.getId());
    }

    public UUID boundContext() {
        if (Objects.isNull(purchaseType)) {
            return null;
        }
        if (purchaseType.bindsToDoorAd()) {
            return doorAdId;
        }
        return purchaseType.bindsToTargetUser() ? targetUserId : null;
    }

    public boolean isFor(final RewardPurchaseType requestedType, final UUID requestedContext) {
        return Objects.nonNull(purchaseType)
                && purchaseType == requestedType
                && Objects.equals(boundContext(), requestedContext);
    }

    public RewardedAdVerification consumeBy(
            final UUID loginUserId,
            final RewardPurchaseType requestedType,
            final UUID requestedContext,
            final LocalDateTime now) {

        if (!isSignatureVerified()) {
            throw new RewardSignatureNotVerifiedException();
        }
        if (!isOwnedBy(loginUserId)) {
            throw new RewardTransactionNotOwnedException();
        }
        if (!isFor(requestedType, requestedContext)) {
            throw new RewardTransactionAdMismatchException();
        }
        if (isConsumed()) {
            throw new RewardTransactionAlreadyUsedException();
        }

        this.consumedAt = now;
        this.consumedDoorAdId = doorAdId;
        return this;
    }
}
