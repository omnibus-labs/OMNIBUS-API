package umonaz.omnibus.postit.entitlement;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.postit.repository.OwnerOnlyEntitlementRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.utils.KstTime;

/**
 * 결제로 적립한 크레딧을 보는 「문 주인에게만 공개」 권한 판정.
 *
 * <p>이전 구현({@code PremiumBasedOwnerOnlyEntitlementChecker})은 {@code PrimarySetting.isPremium}
 * 플래그 하나만 봤는데, 그 플래그를 켜 주는 경로가 서비스 어디에도 없어 실제로 통과하는 것은 인연뿐이었다.
 * 이제 {@code OwnerOnlyEntitlementFacade#purchase} 가 크레딧을 적립하고, 저장 1회가 하나를 쓴다.
 *
 * <p><b>유료 플랜(isPremium)은 남겨 두되 차감하지 않는다.</b> 요청서는 두 권한을 분리하라고 했고 그대로
 * 나눴다 — 크레딧만으로 owner-only 가 되고, 플래그는 필요 조건이 아니다. 그러면서도 플래그를 무시하지
 * 않는 것은, 이 플래그가 켜진 계정에게 「무제한」을 판 것으로 읽히기 때문이다. 무제한에서 횟수를 빼면
 * 잔여가 음수로 흐르거나 무제한이 아니게 된다. 판정만 통과시키고 크레딧은 건드리지 않는다.
 *
 * <p>지금 이 플래그를 켜 주는 경로는 여전히 없다. 그래서 실제로 도는 판정은 크레딧 하나뿐이고,
 * 플래그 분기는 유료 플랜이 생기는 날 이 클래스를 다시 열지 않기 위한 자리다.
 */
@Component
@RequiredArgsConstructor
public class CreditBasedOwnerOnlyEntitlement implements OwnerOnlyEntitlementChecker, OwnerOnlyEntitlementConsumer {

    private final OwnerOnlyEntitlementRepository ownerOnlyEntitlementRepository;

    @Override
    public boolean hasOwnerOnlyVisibilityEntitlement(final Users user) {
        if (Objects.isNull(user) || Objects.isNull(user.getId())) {
            return false;
        }
        return hasUnlimitedPlan(user) || countRemainingCredits(user.getId()) > 0;
    }

    @Override
    public int countRemainingCredits(final UUID userId) {
        if (Objects.isNull(userId)) {
            return 0;
        }
        return Math.toIntExact(ownerOnlyEntitlementRepository.countByUserIdAndConsumedAtIsNull(userId));
    }

    /**
     * 크레딧 하나를 잠그고 소비한다. 부르는 쪽의 트랜잭션 안에서 돈다.
     *
     * <p>{@code @Transactional} 을 여기 붙이지 않는다. 비관적 잠금과 소비 표시는 포스트잇 저장과 <b>같은</b>
     * 트랜잭션에서 끝나야 한다. 여기서 트랜잭션을 따로 열면 저장이 뒤에 실패해도 크레딧만 사라진다.
     * 호출자({@code RegisterPostItUseCase} · {@code EditPostItUseCase})가 이미 트랜잭션 안이다.
     */
    @Override
    public boolean consumeOwnerOnlyVisibilityEntitlement(final Users user) {
        if (Objects.isNull(user) || Objects.isNull(user.getId())) {
            return false;
        }

        if (hasUnlimitedPlan(user)) {
            return true;
        }

        final List<OwnerOnlyEntitlement> oldest =
                ownerOnlyEntitlementRepository.lockOldestUnconsumed(user.getId(), PageRequest.of(0, 1));

        return !oldest.isEmpty() && oldest.getFirst().consume(now());
    }

    /** 유료 플랜 계정. 크레딧 없이 통과하고 차감도 없다. */
    private boolean hasUnlimitedPlan(final Users user) {
        return Objects.nonNull(user.getPrimarySetting())
                && Boolean.TRUE.equals(user.getPrimarySetting().getIsPremium());
    }

    /** 소비 시각도 서비스의 다른 시각과 같은 KST 기준으로 적는다. */
    private LocalDateTime now() {
        return ZonedDateTime.now(KstTime.ZONE).toLocalDateTime();
    }
}
