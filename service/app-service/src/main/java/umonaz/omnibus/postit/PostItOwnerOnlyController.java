package umonaz.omnibus.postit;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.postit.dto.OwnerOnlyEligibilityResponse;
import umonaz.omnibus.postit.dto.OwnerOnlyPurchaseRequest;
import umonaz.omnibus.postit.dto.OwnerOnlyPurchaseResponse;
import umonaz.omnibus.postit.facade.OwnerOnlyEntitlementFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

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
