package umonaz.omnibus.postit.validator;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.postit.exception.OwnerOnlyVisibilityNotAllowedException;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 「문 주인에게만 공개」(visibleToPublic=false) 설정 권한 검증.
 *
 * <p>인연이면 무료로 허용하고, 비인연이면 유료 권한(entitlement)을 보유한 경우에만 허용한다.
 * 생성(POST)과 수정(PATCH)이 같은 규칙을 쓰도록 한곳에 모아둔다.
 */
@Component
@RequiredArgsConstructor
public class OwnerOnlyVisibilityValidator {

    private final RelationLoader relationLoader;
    private final OwnerOnlyEntitlementChecker ownerOnlyEntitlementChecker;

    /**
     * 「문 주인에게만 공개」로 설정할 수 있는지 검증한다.
     *
     * @param requestedVisibleToPublic 요청된 공개 범위. null(미전송) 또는 true(전체 공개)면 검증 없이 통과한다.
     * @throws OwnerOnlyVisibilityNotAllowedException 인연도 아니고 유료 권한도 없는 경우
     */
    public void validate(
            final Boolean requestedVisibleToPublic,
            final Users authorUser,
            final UUID authorUserId,
            final UUID ownerUserId) {

        if (!Boolean.FALSE.equals(requestedVisibleToPublic)) {
            return;
        }

        if (relationLoader.existsAcceptedBetween(authorUserId, ownerUserId)) {
            return;
        }

        if (ownerOnlyEntitlementChecker.hasOwnerOnlyVisibilityEntitlement(authorUser)) {
            return;
        }

        throw new OwnerOnlyVisibilityNotAllowedException();
    }
}
