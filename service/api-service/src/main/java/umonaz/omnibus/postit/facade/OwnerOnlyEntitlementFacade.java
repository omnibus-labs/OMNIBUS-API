package umonaz.omnibus.postit.facade;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyEligibility;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyPurchase;
import umonaz.omnibus.postit.exception.OwnerOnlyPaymentAlreadyUsedException;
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

    /**
     * 인앱 결제 성공을 받아 「문 주인에게만 공개」 1회분 권한을 적립한다.
     *
     * <p>같은 결제 식별자로 다시 들어오면 적립하지 않고 현재 잔여만 돌려준다. 결제가 성공한 뒤 응답을 받지
     * 못한 앱이 재시도하는 경우가 있어, 한 번의 결제가 두 번의 크레딧이 되지 않게 한다. 다른 사용자가 쓴
     * 식별자는 postIt-009 로 거절한다 — 그대로 통과시키면 결제 한 건이 여러 사람의 권한이 된다.
     *
     * <p>ponytail: 결제 검증 없음 — PG·스토어 영수증 연동이 없어 {@code paymentId} 를 멱등 키로만 쓴다.
     * 그래서 {@code mock_*} 같은 임의의 문자열로도 권한이 적립되고, 이것이 앱의 목업 구매 버튼과 dev·staging
     * QA 가 지금 기대는 경로다. 별도 설정으로 목업만 가려내지 않은 것은, 가려낼 기준이 곧 「진짜 결제인지」인데
     * 그 판단을 할 수 있는 것이 아직 없어 접두사 규칙이 보안이 아니라 관례에 그치기 때문이다.
     * 노크의 「추가 노크 1회」({@code KnockFacade#paidKnock})가 같은 상태이고, 결제 도메인이 생기면
     * 저장 직전에 검증을 끼우는 자리도 같다.
     */
    @Transactional
    public OwnerOnlyPurchase purchase(final UUID userId, final String paymentId) {
        final Optional<OwnerOnlyEntitlement> alreadyPaid = ownerOnlyEntitlementRepository.findByPaymentId(paymentId);
        if (alreadyPaid.isPresent()) {
            if (!alreadyPaid.get().isOwnedBy(userId)) {
                throw new OwnerOnlyPaymentAlreadyUsedException();
            }
            return OwnerOnlyPurchase.alreadyGranted(ownerOnlyEntitlementChecker.countRemainingCredits(userId));
        }

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException();
        }

        ownerOnlyEntitlementRepository.save(
                OwnerOnlyEntitlement.purchased(userRepository.getReferenceById(userId), paymentId));

        return OwnerOnlyPurchase.granted(ownerOnlyEntitlementChecker.countRemainingCredits(userId));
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
