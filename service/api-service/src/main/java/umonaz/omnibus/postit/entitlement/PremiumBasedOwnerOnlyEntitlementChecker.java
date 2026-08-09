package umonaz.omnibus.postit.entitlement;

import java.util.Objects;
import org.springframework.stereotype.Component;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * {@link OwnerOnlyEntitlementChecker} 의 최소 구현.
 *
 * <p>결제/크레딧 인프라가 아직 없으므로, 유료 플랜 플래그({@code PrimarySetting.isPremium})를
 * 「문 주인에게만 공개」 유료 권한의 대용으로 사용한다. 실제 결제/크레딧 연동이 도입되면
 * 이 구현체를 교체(또는 결제 조회 로직으로 대체)한다.
 */
@Component
public class PremiumBasedOwnerOnlyEntitlementChecker implements OwnerOnlyEntitlementChecker {

    @Override
    public boolean hasOwnerOnlyVisibilityEntitlement(final Users user) {
        return Objects.nonNull(user)
                && Objects.nonNull(user.getPrimarySetting())
                && Boolean.TRUE.equals(user.getPrimarySetting().getIsPremium());
    }
}
