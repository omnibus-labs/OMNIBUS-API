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
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;
import umonaz.omnibus.postit.domain.projection.PostItAttachEligibility;
import umonaz.omnibus.postit.domain.projection.PostItAttachPurchase;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.repository.PostItAttachCreditRepository;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 포스트잇 일일 작성 한도의 사전 확인과 「추가 작성 1회」 크레딧 구매.
 *
 * <p>쓰는 자리는 여기가 아니다. 무료·크레딧을 실제로 소비하는 것은 포스트잇 저장 트랜잭션 안의 {@link PostItAttachQuota#consume} 이다.
 * 앱의 흐름이 「저장 → postIt-010 → 구매 다이얼로그 → 결제 → <b>같은 저장을 다시</b>」라, 구매는 크레딧만 적립하고 포스트잇을 만들지 않는다.
 */
@Service
@RequiredArgsConstructor
public class PostItAttachQuotaFacade {

    private final PostItAttachQuota postItAttachQuota;
    private final PostItAttachCreditRepository postItAttachCreditRepository;
    private final UserRepository userRepository;
    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    /**
     * 이 문에 지금 포스트잇을 남길 수 있는지 미리 알려 준다.
     *
     * <p>이 답으로 저장을 건너뛰지 않는다. 확인과 저장 사이에 다른 요청(다른 기기)이 무료나 크레딧을 써 버릴 수 있어 최종 판정은 저장
     * 트랜잭션에서 한 번 더 한다. 여기서 「가능」이었는데 저장이 postIt-010 으로 막히는 경우가 정상 흐름에 있다.
     *
     * <p>한도만 본다. 차단(postIt-008)·문 없음(postIt-003)·공개 범위 권한(postIt-005)은 이 답에 들어 있지 않다.
     */
    @Transactional(readOnly = true)
    public PostItAttachEligibility checkEligibility(final UUID userId, final UUID targetUserId) {
        verifyTarget(userId, targetUserId);
        return postItAttachQuota.evaluate(userId, targetUserId);
    }

    /**
     * 보상형 광고를 본 사실을 받아 이 문에 쓸 「추가 작성 1회」 크레딧을 적립한다.
     *
     * <p>같은 사람이 같은 문에 같은 요청 식별자로 다시 보내면 적립하지 않고 현재 잔여만 돌려준다. 응답을 못 받은 앱의 재시도다.
     * 다른 사람이 쓴 식별자, 또는 같은 사람이라도 <b>다른 문</b>에 쓴 식별자는 postIt-009 로 거절한다 — 크레딧이 문에 묶이므로 그대로
     * 돌려주면 앱은 이 문에 적립된 줄 알고 다시 저장했다가 postIt-010 을 받는다.
     *
     * <p>무료가 남아 있어도 적립한다. 쓰는 순서가 무료 → 유료라 산 크레딧이 사라지지 않는다.
     *
     * <p><b>자격은 {@link RewardedAdVerificationGuard} 가 판정한다.</b> 지금까지 이 API 는 앱이 만든 문자열 하나로 열렸고
     * {@code mock_...} 같은 아무 값이나 통했다. 오픈 베타 동안 인앱 결제 자리를 광고 시청이 대신하므로, 통과의 근거는 Google 이
     * 서명해 보낸 SSV 기록이고 그 사실 하나당 크레딧 하나다. 검증이 켜진 환경({@code omnibus.ad.ssv.required})에서는 리워드 없이
     * 식별자만 보내면 AD-006 이다.
     *
     * <p><b>멱등 확인이 리워드 소비보다 앞이다.</b> 순서를 뒤집으면 응답을 못 받은 앱의 재시도가 리워드를 한 번 더 태우고, 그때는
     * 쓸 리워드가 없어 AD-006 을 받는다 — 이미 적립된 크레딧을 두고 사용자가 광고를 또 본다. 재시도가 먼저 걸리면 리워드는
     * 손대지 않은 채 같은 잔여가 돌아간다.
     *
     * <p>식별자는 앱이 보내면 그 값을, 보내지 않으면 소비한 리워드의 {@code transaction_id} 를 쓴다. 둘 다 없으면 AD-006 이다 —
     * 멱등 키가 없는 적립은 재시도가 크레딧을 두 번 만든다. 검증을 끈 환경에서만 닿는 자리이며, 그 환경의 앱은 지금도 식별자를 보낸다.
     */
    @Transactional
    public PostItAttachPurchase purchaseExtraAttach(
            final UUID userId, final UUID targetUserId, final String paymentId) {
        if (StringUtils.hasText(paymentId)) {
            final Optional<PostItAttachCredit> alreadyPaid = postItAttachCreditRepository.findByPaymentId(paymentId);
            if (alreadyPaid.isPresent()) {
                if (!alreadyPaid.get().isPurchaseOf(userId, targetUserId)) {
                    throw new PostItPaymentAlreadyUsedException();
                }
                return PostItAttachPurchase.alreadyGranted(postItAttachQuota.countPaidCredits(userId, targetUserId));
            }
        }

        verifyTarget(userId, targetUserId);

        final RewardedAdVerification reward = rewardedAdVerificationGuard.validateAndConsume(
                userId, RewardPurchaseType.POSTIT_ATTACH, targetUserId, LocalDateTime.now());

        postItAttachCreditRepository.save(PostItAttachCredit.purchased(
                userRepository.getReferenceById(userId),
                userRepository.getReferenceById(targetUserId),
                purchaseKey(reward, paymentId)));

        return PostItAttachPurchase.granted(postItAttachQuota.countPaidCredits(userId, targetUserId));
    }

    /**
     * 적립에 남길 멱등 키.
     *
     * <p>앱이 보낸 값을 우선한다. 재시도가 같은 키로 들어와야 앞선 적립을 찾을 수 있는데, 리워드의
     * {@code transaction_id} 는 앱이 알 수 없어 재시도에 다시 실을 수 없다.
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

    /** 자기 문은 포스트잇 대상이 아니다(postIt-002). 없는 사용자는 USER-003. */
    private void verifyTarget(final UUID userId, final UUID targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new AttachOwnDoorForBiddenException();
        }
        if (!userRepository.existsById(targetUserId)) {
            throw new UserNotFoundException();
        }
    }
}
