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
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.exception.RewardSignatureNotVerifiedException;
import umonaz.omnibus.ad.exception.RewardTransactionAdMismatchException;
import umonaz.omnibus.ad.exception.RewardTransactionAlreadyUsedException;
import umonaz.omnibus.ad.exception.RewardTransactionNotOwnedException;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * Google 이 서명해 보낸 「보상형 광고 리워드를 지급했다」는 사실 한 건.
 *
 * <p>앱이 보내던 {@code rewardedAdCompleted} 를 대신한다. 그 값은 앱이 만드는 boolean 이라 광고를 보지 않고도
 * true 를 실을 수 있었고, 그러면 전단지 삭제가 사실상 무료였다. 여기 남는 것은 Google 이 서명한 사실이고,
 * 전단지 삭제는 그 사실 하나당 한 번만 통과한다.
 *
 * <p>{@link #consumedAt} 이 비어 있으면 아직 쓰지 않은 리워드다. 쓴 뒤에도 행은 남긴다. 「언제 받아서 언제 어느
 * 전단지에 썼는지」가 광고 정산과 CS 의 근거다.
 *
 * <p>{@link #signatureVerified} 는 저장된 행에서 항상 참이다. 서명 검증에 실패한 콜백은 애초에 저장하지 않는다
 * (인증 없는 엔드포인트라 실패한 것까지 남기면 아무나 이 표를 불릴 수 있다). 그럼에도 컬럼을 두고 소비 시점에
 * 다시 보는 것은, 「서명이 검증된 리워드인가」를 추측이 아니라 기록으로 읽기 위해서다. 나중에 실패 콜백을 감사
 * 목적으로 남기기로 해도 소비 규칙은 그대로 맞다.
 */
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

    /** 결제·거래 식별자 길이 상한. 컬럼 정의와 같은 값이다. */
    public static final int MAX_TRANSACTION_ID_LENGTH = 100;

    /** {@code custom_data} 보관 상한. AdMob 은 더 긴 값도 허용하지만 우리 계약은 짧은 JSON 하나뿐이다. */
    public static final int MAX_CUSTOM_DATA_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "reward_verification_id")
    private UUID id;

    /** Google SSV 의 {@code transaction_id}. 앱이 삭제 요청에 그대로 실어 보낸다. */
    @Column(name = "transaction_id", length = MAX_TRANSACTION_ID_LENGTH, nullable = false)
    private String transactionId;

    @Column(name = "ad_unit_id", length = 100)
    private String adUnitId;

    @Column(name = "reward_amount")
    private Integer rewardAmount;

    @Column(name = "reward_item", length = 100)
    private String rewardItem;

    /** Google 이 보낸 epoch milliseconds. 우리 기준으로 바꾸지 않고 받은 그대로 둔다. */
    @Column(name = "ssv_timestamp")
    private Long ssvTimestamp;

    /**
     * 앱이 SSV 옵션에 넣은 로그인 사용자. 비어 있을 수 있다.
     *
     * <p>Google 은 앱이 준 문자열을 그대로 돌려주므로 탈퇴한 사용자나 UUID 가 아닌 값이 올 수 있다. 그때 콜백을
     * 거절하면 Google 이 영영 재시도하고 기록도 남지 않는다. 사용자를 비운 채 행만 남기면 이 리워드는
     * {@link #consumeBy} 의 본인 확인에서 걸려 쓸 수 없다 — 안전한 쪽으로 자연히 떨어진다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "login_user_id", referencedColumnName = "id")
    private Users loginUser;

    /** SSV 의 {@code custom_data} 원문. 파싱한 값과 별개로 받은 그대로 남긴다. */
    @Column(name = "custom_data", length = MAX_CUSTOM_DATA_LENGTH)
    private String customData;

    /** {@code custom_data} 에서 뽑은 대상 전단지. 앱이 보낸 값이라 존재하지 않는 id 일 수 있어 FK 를 걸지 않는다. */
    @Column(name = "door_ad_id")
    private UUID doorAdId;

    /** {@code custom_data} 에서 뽑은 삭제 경로. 통계용이며 소비 판정에는 쓰지 않는다. */
    @Enumerated(EnumType.STRING)
    @Column(name = "delete_source", length = 20)
    private DeleteSource deleteSource;

    @Column(name = "signature_verified", nullable = false)
    @Builder.Default
    private Boolean signatureVerified = Boolean.FALSE;

    /** 이 리워드를 쓴 시각. 아직 안 썼으면 비어 있다. */
    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    /** 실제로 지운 전단지. {@link #doorAdId} 와 같아야 소비된다. */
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

    /**
     * 이 리워드를 써서 전단지 하나를 지운다.
     *
     * <p>검사 순서는 서명(403) → 본인(403) → 대상 전단지(403) → 이미 사용(409)이다. 본인 확인을 사용 여부보다
     * 먼저 보는 것은, 남의 {@code transaction_id} 를 넣어 본 사람에게 그 리워드가 이미 쓰였는지 알려 주지 않기
     * 위해서다. 노크({@code Knock#grantBy})가 같은 이유로 같은 순서를 쓴다.
     *
     * <p>대상 전단지를 확인하는 이유는 리워드가 「광고 1회」가 아니라 「이 전단지를 지울 권리 1회」이기 때문이다.
     * 앱은 광고를 띄울 때 지울 전단지를 {@code custom_data} 에 적어 두고, Google 이 그것을 그대로 돌려준다.
     * 확인하지 않으면 리워드 하나로 아무 전단지나 고를 수 있어, 앱이 지정한 대상이 의미를 잃는다.
     *
     * @throws RewardSignatureNotVerifiedException 서명이 검증되지 않은 기록 (AD-010)
     * @throws RewardTransactionNotOwnedException 다른 사용자의 리워드 (AD-007)
     * @throws RewardTransactionAdMismatchException 다른 전단지를 위한 리워드 (AD-008)
     * @throws RewardTransactionAlreadyUsedException 이미 쓴 리워드 (AD-009)
     */
    public RewardedAdVerification consumeBy(
            final UUID loginUserId, final UUID targetDoorAdId, final LocalDateTime now) {

        if (!isSignatureVerified()) {
            throw new RewardSignatureNotVerifiedException();
        }
        if (!isOwnedBy(loginUserId)) {
            throw new RewardTransactionNotOwnedException();
        }
        if (Objects.isNull(doorAdId) || !doorAdId.equals(targetDoorAdId)) {
            throw new RewardTransactionAdMismatchException();
        }
        if (isConsumed()) {
            throw new RewardTransactionAlreadyUsedException();
        }

        this.consumedAt = now;
        this.consumedDoorAdId = targetDoorAdId;
        return this;
    }
}
