package umonaz.omnibus.postit.validator;

import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import umonaz.omnibus.postit.exception.OwnerOnlyVisibilityNotAllowedException;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 「문 주인에게만 공개」(visibleToPublic=false) 설정 권한 검증.
 *
 * <p>인연이면 무료로 허용하고, 비인연이면 유료 권한(entitlement)을 1회분 써서 허용한다.
 * 생성(POST)과 수정(PATCH)이 같은 규칙을 쓰도록 한곳에 모아둔다.
 *
 * <p>한동안 이 검증은 {@code omnibus.postit.owner-only.require-entitlement} 로 꺼 둔 상태였다.
 * 유료 권한을 켜 주는 경로가 서비스 어디에도 없어, 실제로 통과하는 것은 인연뿐이고 나머지는 「구매가
 * 필요합니다」라는 안내와 함께 살 방법 없이 막혔기 때문이다. 이제 구매
 * ({@code POST /api/postIt/owner-only/purchase})가 생겨 <b>기본값을 true 로 되돌린다.</b>
 * 스위치 자체는 남긴다 — 결제 경로에 문제가 생겼을 때 배포 없이 다시 풀 수 있는 자리가 하나 있어야 한다.
 *
 * <p>검증을 켜도 <b>읽는 쪽은 그대로다.</b> {@code PostItRepository} 의 조회자 기준 필터가 비공개 포스트잇을
 * 문 주인과 작성자에게만 내보낸다. 이 스위치가 정하는 것은 「비공개로 <i>쓸</i> 수 있는가」 하나뿐이고,
 * 「누가 <i>볼</i> 수 있는가」는 건드리지 않는다.
 */
@Component
public class OwnerOnlyVisibilityValidator {

    private final RelationLoader relationLoader;
    private final OwnerOnlyEntitlementConsumer ownerOnlyEntitlementConsumer;
    private final boolean requireEntitlement;

    public OwnerOnlyVisibilityValidator(
            final RelationLoader relationLoader,
            final OwnerOnlyEntitlementConsumer ownerOnlyEntitlementConsumer,
            @Value("${omnibus.postit.owner-only.require-entitlement:true}") final boolean requireEntitlement) {
        this.relationLoader = relationLoader;
        this.ownerOnlyEntitlementConsumer = ownerOnlyEntitlementConsumer;
        this.requireEntitlement = requireEntitlement;
    }

    /**
     * 「문 주인에게만 공개」로 설정할 수 있는지 검증하고, 유료 권한으로 통과하는 경우 1회분을 차감한다.
     *
     * <p>이름에 소비가 드러나 있는 것은 이 호출에 부수 효과가 있기 때문이다. 확인과 차감을 나누면 그 사이에
     * 다른 요청이 같은 크레딧을 가져가, 한 번 산 권한으로 두 번 저장된다. 차감은 부르는 쪽의 트랜잭션 안에서
     * 일어나므로, 뒤이은 저장이 실패하면 크레딧도 함께 되돌아간다.
     *
     * <p>인연이면 차감하지 않는다. 인연에게는 무료인 기능이라 크레딧을 가진 사람이 인연의 문에 쓸 때 그
     * 크레딧이 소모되면 안 된다. 그래서 인연 여부를 <b>먼저</b> 본다.
     *
     * <p>당사자를 특정할 수 없으면(둘 중 하나라도 null) 거절한다. 인연 여부는 두 사람이 있어야 물을 수 있는
     * 질문이라, 한쪽이 비면 조회가 「인연 아님」을 돌려주고 그대로 유료 권한 차감으로 흘러간다. 판정할 수 없는
     * 것을 판정한 척하지 않고 여기서 끊는다.
     *
     * @param requestedVisibleToPublic 요청된 공개 범위. null(미전송) 또는 true(전체 공개)면 검증 없이 통과한다.
     * @throws OwnerOnlyVisibilityNotAllowedException 인연도 아니고 쓸 유료 권한도 없는 경우
     */
    public void validateAndConsume(
            final Boolean requestedVisibleToPublic,
            final Users authorUser,
            final UUID authorUserId,
            final UUID ownerUserId) {

        if (!Boolean.FALSE.equals(requestedVisibleToPublic)) {
            return;
        }

        if (!requireEntitlement) {
            return;
        }

        if (Objects.isNull(authorUserId) || Objects.isNull(ownerUserId)) {
            throw new OwnerOnlyVisibilityNotAllowedException();
        }

        if (relationLoader.existsAcceptedBetween(authorUserId, ownerUserId)) {
            return;
        }

        if (ownerOnlyEntitlementConsumer.consumeOwnerOnlyVisibilityEntitlement(authorUser)) {
            return;
        }

        throw new OwnerOnlyVisibilityNotAllowedException();
    }
}
