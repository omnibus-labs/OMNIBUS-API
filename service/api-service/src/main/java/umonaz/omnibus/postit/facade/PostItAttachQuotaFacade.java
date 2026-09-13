package umonaz.omnibus.postit.facade;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
     * 인앱 결제 성공을 받아 이 문에 쓸 「추가 작성 1회」 크레딧을 적립한다.
     *
     * <p>같은 사람이 같은 문에 같은 결제 식별자로 다시 보내면 적립하지 않고 현재 잔여만 돌려준다. 결제 성공 뒤 응답을 못 받은 앱의 재시도다.
     * 다른 사람이 쓴 식별자, 또는 같은 사람이라도 <b>다른 문</b>에 쓴 식별자는 postIt-009 로 거절한다 — 크레딧이 문에 묶이므로 그대로
     * 돌려주면 앱은 이 문에 적립된 줄 알고 다시 저장했다가 postIt-010 을 받는다.
     *
     * <p>무료가 남아 있어도 적립한다. 쓰는 순서가 무료 → 유료라 산 크레딧이 사라지지 않는다.
     *
     * <p>ponytail: 결제 검증 없음 — PG·스토어 영수증 연동이 없어 {@code paymentId} 를 멱등 키로만 쓴다. {@code mock_*} 같은 임의의
     * 문자열로도 적립된다. 「문 주인에게만 공개」 구매({@code OwnerOnlyEntitlementFacade#purchase})·노크({@code KnockFacade#paidKnock})와
     * 같은 상태이고, 결제 도메인이 생기면 세 곳의 저장 직전에 같은 검증을 끼운다.
     */
    @Transactional
    public PostItAttachPurchase purchaseExtraAttach(
            final UUID userId, final UUID targetUserId, final String paymentId) {
        final Optional<PostItAttachCredit> alreadyPaid = postItAttachCreditRepository.findByPaymentId(paymentId);
        if (alreadyPaid.isPresent()) {
            if (!alreadyPaid.get().isPurchaseOf(userId, targetUserId)) {
                throw new PostItPaymentAlreadyUsedException();
            }
            return PostItAttachPurchase.alreadyGranted(postItAttachQuota.countPaidCredits(userId, targetUserId));
        }

        verifyTarget(userId, targetUserId);

        postItAttachCreditRepository.save(PostItAttachCredit.purchased(
                userRepository.getReferenceById(userId), userRepository.getReferenceById(targetUserId), paymentId));

        return PostItAttachPurchase.granted(postItAttachQuota.countPaidCredits(userId, targetUserId));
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
