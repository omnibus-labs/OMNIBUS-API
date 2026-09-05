package umonaz.omnibus.postit.validator;

import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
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
 *
 * <p>다만 이 규칙은 지금 <b>지킬 수 없는 규칙</b>이다. 유료 권한은
 * {@link umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker} 가 사용자의 유료 플랜 플래그로 판정하는데,
 * 그 플래그를 켜 주는 경로가 서비스 어디에도 없다. 결제도 없고 관리자 화면도 없어, 실제로 통과하는 것은
 * 인연뿐이고 나머지는 「구매가 필요합니다」라는 안내와 함께 살 방법 없이 막힌다. 앱은 공개 범위 선택
 * UI 를 이미 내보내고 있어 개발·QA 가 이 지점에서 멈춘다.
 *
 * <p>그래서 검증을 지우는 대신 {@code omnibus.postit.owner-only.require-entitlement} 로 켜고 끈다.
 * 결제가 붙는 날 되돌릴 것이 값 하나뿐이라, 「임시로 풀어 둔 검증」이 코드에서 사라져 영영 돌아오지 않는
 * 흔한 결말을 피한다.
 *
 * <p><b>기본값은 false(검증 끔)이고, 이것이 결제 연동 전까지의 정책이다.</b> 기본값을 true 로 두고 설정으로
 * 덮는 편이 안전하지만, 이 저장소는 {@code application.yml} 을 통째로 버전 관리에서 빼 두었다(.gitignore).
 * 그러면 실제로 도는 값이 환경마다 손으로 맞춰야 하는 값이 되어, 어느 환경이 열려 있고 어느 환경이 닫혀
 * 있는지 코드만 봐서는 알 수 없다. 지금 정책이 「푼다」이므로 <b>버전 관리되는 유일한 자리인 이 기본값</b>에
 * 그대로 적는다. 결제·entitlement 가 붙는 날 이 기본값을 {@code true} 로 되돌리는 것이 복원 절차다.
 *
 * <p>풀어 두는 동안 열리는 것은 <b>돈을 내지 않고 유료 표시를 고르는 것</b>뿐이다. 애초에 낼 방법이 없어
 * 잃을 매출이 없고, 「문 주인에게만 공개」는 더 넓게 보이는 설정이 아니라 더 좁게 보이는 설정이라 이
 * 완화로 남의 글이 새어 나가지 않는다.
 *
 * <p>검증을 끄더라도 <b>읽는 쪽은 그대로다.</b> {@code PostItRepository} 의 조회자 기준 필터가 여전히
 * 비공개 포스트잇을 문 주인과 작성자에게만 내보낸다. 이 스위치가 여는 것은 「비공개로 <i>쓸</i> 수 있는가」
 * 하나뿐이고, 「누가 <i>볼</i> 수 있는가」는 건드리지 않는다.
 */
@Component
public class OwnerOnlyVisibilityValidator {

    private final RelationLoader relationLoader;
    private final OwnerOnlyEntitlementChecker ownerOnlyEntitlementChecker;
    private final boolean requireEntitlement;

    public OwnerOnlyVisibilityValidator(
            final RelationLoader relationLoader,
            final OwnerOnlyEntitlementChecker ownerOnlyEntitlementChecker,
            @Value("${omnibus.postit.owner-only.require-entitlement:false}") final boolean requireEntitlement) {
        this.relationLoader = relationLoader;
        this.ownerOnlyEntitlementChecker = ownerOnlyEntitlementChecker;
        this.requireEntitlement = requireEntitlement;
    }

    /**
     * 「문 주인에게만 공개」로 설정할 수 있는지 검증한다.
     *
     * <p>당사자를 특정할 수 없으면(둘 중 하나라도 null) 거절한다. 인연 여부는 두 사람이 있어야 물을 수 있는
     * 질문이라, 한쪽이 비면 조회가 「인연 아님」을 돌려주고 그대로 유료 권한 판정으로 흘러간다. 판정할 수 없는
     * 것을 판정한 척하지 않고 여기서 끊는다.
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

        if (!requireEntitlement) {
            return;
        }

        if (Objects.isNull(authorUserId) || Objects.isNull(ownerUserId)) {
            throw new OwnerOnlyVisibilityNotAllowedException();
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
