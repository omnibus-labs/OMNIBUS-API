package umonaz.omnibus.postit.facade;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyEligibility;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyPurchase;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker;
import umonaz.omnibus.postit.repository.OwnerOnlyEntitlementRepository;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 「문 주인에게만 공개」 유료 권한의 구매와 사전 확인.
 *
 * <p>쓰는 자리는 여기가 아니다. 권한을 실제로 소비하는 것은 포스트잇 저장·수정 트랜잭션 안의
 * {@code OwnerOnlyVisibilityValidator} 다. 구매(적립)와 소비를 나눈 것은 앱의 흐름이 그렇기 때문이다 —
 * 저장이 postIt-005 로 막히면 구매 다이얼로그를 띄우고, 결제가 끝난 뒤 <b>같은 저장을 다시</b> 보낸다.
 * 구매 시점에는 어느 문에 무엇을 쓸지 아직 정해지지 않았다.
 */
@Service
@RequiredArgsConstructor
public class OwnerOnlyEntitlementFacade {

    private final OwnerOnlyEntitlementRepository ownerOnlyEntitlementRepository;
    private final OwnerOnlyEntitlementChecker ownerOnlyEntitlementChecker;
    private final RelationLoader relationLoader;
    private final UserRepository userRepository;
    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    /**
     * 보상형 광고를 본 사실을 받아 「문 주인에게만 공개」 1회분 권한을 적립한다.
     *
     * <p>같은 요청 식별자로 다시 들어오면 적립하지 않고 현재 잔여만 돌려준다. 응답을 받지 못한 앱이 재시도하는
     * 경우가 있어, 한 번의 시청이 두 번의 크레딧이 되지 않게 한다. 다른 사용자가 쓴 식별자는 postIt-009 로
     * 거절한다 — 그대로 통과시키면 한 건이 여러 사람의 권한이 된다.
     *
     * <p><b>자격은 {@link RewardedAdVerificationGuard} 가 판정한다.</b> 지금까지 이 API 는 {@code mock_*} 같은
     * 임의의 문자열로도 권한을 적립했다. 이제 Google 이 서명한 SSV 기록 하나당 권한 하나이며, 검증이 켜진
     * 환경에서는 식별자만으로는 아무것도 열리지 않는다.
     *
     * <p><b>대상 사용자를 묻지 않는다.</b> 이 권한은 어느 문에 쓸지 살 때 정해지지 않는다 — 앱의 흐름이
     * 「저장 실패(postIt-005) → 구매 → <b>같은 저장을 다시</b>」라 구매 요청 자체에 문이 실려 오지 않는다.
     * 그래서 {@code custom_data} 도 {@code {"purchaseType":"POSTIT_OWNER_ONLY"}} 하나면 된다. 없는 값을 계약에
     * 넣으면 앱이 채울 수 없는 칸이 하나 생기고, 그 칸이 비면 리워드가 통째로 죽는다.
     *
     * <p>멱등 확인이 리워드 소비보다 앞이다. 순서를 뒤집으면 재시도가 리워드를 한 번 더 태우고, 그때는 쓸
     * 리워드가 없어 AD-006 을 받는다 — 이미 적립된 권한을 두고 사용자가 광고를 또 본다.
     */
    @Transactional
    public OwnerOnlyPurchase purchase(final UUID userId, final String paymentId) {
        if (StringUtils.hasText(paymentId)) {
            final Optional<OwnerOnlyEntitlement> alreadyPaid =
                    ownerOnlyEntitlementRepository.findByPaymentId(paymentId);
            if (alreadyPaid.isPresent()) {
                if (!alreadyPaid.get().isOwnedBy(userId)) {
                    throw new PostItPaymentAlreadyUsedException();
                }
                return OwnerOnlyPurchase.alreadyGranted(ownerOnlyEntitlementChecker.countRemainingCredits(userId));
            }
        }

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException();
        }

        final RewardedAdVerification reward = rewardedAdVerificationGuard.validateAndConsume(
                userId, RewardPurchaseType.POSTIT_OWNER_ONLY, null, LocalDateTime.now());

        ownerOnlyEntitlementRepository.save(OwnerOnlyEntitlement.purchased(
                userRepository.getReferenceById(userId), purchaseKey(reward, paymentId)));

        return OwnerOnlyPurchase.granted(ownerOnlyEntitlementChecker.countRemainingCredits(userId));
    }

    /**
     * 적립에 남길 멱등 키.
     *
     * <p>앱이 보낸 값을 우선한다. 재시도가 같은 키로 들어와야 앞선 적립을 찾을 수 있는데, 리워드의
     * {@code transaction_id} 는 앱이 알 수 없어 재시도에 다시 실을 수 없다. 둘 다 없으면 멱등 키가 없는
     * 적립이 되어 재시도가 권한을 두 번 만든다 — {@code payment_id} 가 NOT NULL 이기도 하다.
     */
    private String purchaseKey(final RewardedAdVerification reward, final String paymentId) {
        if (StringUtils.hasText(paymentId)) {
            return paymentId;
        }
        if (Objects.isNull(reward)) {
            throw new RewardTransactionNotFoundException();
        }
        return reward.getTransactionId();
    }

    /**
     * 이 문에 「문 주인에게만 공개」로 쓸 수 있는지 미리 알려 준다.
     *
     * <p>앱이 공개 범위 UI 를 그리기 전에 부른다. 이 답으로 저장을 건너뛰지는 않는다 — 확인과 저장 사이에
     * 다른 요청이 크레딧을 써 버릴 수 있어, 최종 판정은 저장 트랜잭션 안에서 한 번 더 한다.
     * 여기서 「가능」이 나왔는데 저장이 postIt-005 로 막히는 경우가 정상 흐름에 있다는 뜻이다.
     */
    @Transactional(readOnly = true)
    public OwnerOnlyEligibility checkEligibility(final UUID userId, final UUID targetUserId) {
        final Users user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);

        final int remainingCredits = ownerOnlyEntitlementChecker.countRemainingCredits(userId);
        final boolean entitled =
                remainingCredits > 0 || ownerOnlyEntitlementChecker.hasOwnerOnlyVisibilityEntitlement(user);

        return OwnerOnlyEligibility.of(
                relationLoader.existsAcceptedBetween(userId, targetUserId), entitled, remainingCredits);
    }
}
