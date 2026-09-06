package umonaz.omnibus.api.postit.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.postit.request.OwnerOnlyPurchaseRequest;
import umonaz.omnibus.api.postit.response.OwnerOnlyEligibilityResponse;
import umonaz.omnibus.api.postit.response.OwnerOnlyPurchaseResponse;
import umonaz.omnibus.api.postit.swagger.PostItOwnerOnlyControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.postit.facade.OwnerOnlyEntitlementFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

/**
 * 「문 주인에게만 공개」 유료 권한의 구매·사전 확인 엔드포인트.
 *
 * <p>포스트잇 CRUD 와 컨트롤러를 나눈 것은 다루는 자원이 다르기 때문이다. 여기서 오가는 것은 포스트잇이
 * 아니라 사용자의 권한이고, 구매 시점에는 어느 문에 무엇을 쓸지 아직 정해지지 않았다.
 * 경로만 {@code /api/postIt} 아래에 둔 것은 앱이 이 권한을 포스트잇 기능의 일부로 부르기 때문이다.
 */
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/postIt/owner-only")
public class PostItOwnerOnlyController implements PostItOwnerOnlyControllerSwagger {

    private final OwnerOnlyEntitlementFacade ownerOnlyEntitlementFacade;

    @Override
    @RequestMapping(value = "/purchase", method = RequestMethod.POST)
    public ApiEntity<OwnerOnlyPurchaseResponse> requestPurchaseOwnerOnlyEntitlement(
            @Validated(Create.class) @RequestBody OwnerOnlyPurchaseRequest purchaseRequest,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(OwnerOnlyPurchaseResponse.of(
                ownerOnlyEntitlementFacade.purchase(loginUserId, purchaseRequest.paymentId())));
    }

    @Override
    @RequestMapping(value = "/eligibility", method = RequestMethod.GET)
    public ApiEntity<OwnerOnlyEligibilityResponse> requestCheckOwnerOnlyEligibility(
            @RequestParam(value = "targetUserId") @ValidUUID String targetUserId, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(OwnerOnlyEligibilityResponse.of(
                ownerOnlyEntitlementFacade.checkEligibility(loginUserId, UUID.fromString(targetUserId))));
    }
}
