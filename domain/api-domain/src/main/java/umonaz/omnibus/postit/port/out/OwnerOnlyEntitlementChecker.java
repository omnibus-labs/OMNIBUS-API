package umonaz.omnibus.postit.port.out;

import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 「문 주인에게만 공개」(visibleToPublic=false) 유료 기능에 대한 사용자 권한(entitlement) 확인 포트.
 *
 * <p>비인연 사용자가 「문 주인에게만 공개」로 포스트잇을 작성하려면 별도 유료 권한이 필요하다.
 * 현재는 최소 구현(휴면 상태인 유료 플랜 플래그 재활용)만 제공하며,
 * 추후 실제 결제/크레딧 연동 시 이 포트의 구현체만 교체하면 된다.
 */
public interface OwnerOnlyEntitlementChecker {

    /**
     * 사용자가 「문 주인에게만 공개」 유료 권한을 보유하고 있는지 여부.
     */
    boolean hasOwnerOnlyVisibilityEntitlement(Users user);
}
