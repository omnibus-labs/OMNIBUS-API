package umonaz.omnibus.postit.port.out;

import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 「문 주인에게만 공개」(visibleToPublic=false) 유료 권한 <b>조회</b> 포트.
 *
 * <p>보기만 한다. 실제로 저장을 통과시키는 자리에서는 권한을 한 번 쓰기까지 해야 하므로
 * {@link OwnerOnlyEntitlementConsumer} 를 쓴다. 조회와 소비를 나눈 것은, 여기의 「있다」가
 * 앱의 사전 확인(eligibility)용 답이라 확인과 저장 사이에 다른 요청이 권한을 써 버릴 수 있기 때문이다.
 * 이 포트의 답으로 저장을 허가하면 같은 권한으로 두 번 저장된다.
 */
public interface OwnerOnlyEntitlementChecker {

    /**
     * 사용자가 「문 주인에게만 공개」 유료 권한을 보유하고 있는지 여부.
     */
    boolean hasOwnerOnlyVisibilityEntitlement(Users user);

    /**
     * 남은 유료 권한 횟수. 앱이 「보유 n회」를 그릴 때 쓴다.
     *
     * <p>무제한 사용자(유료 플랜)는 셀 수 있는 잔여가 없어 0 이 나온다. 잔여가 0 이어도
     * {@link #hasOwnerOnlyVisibilityEntitlement} 가 true 일 수 있으므로 두 값을 함께 봐야 한다.
     */
    int countRemainingCredits(UUID userId);
}
