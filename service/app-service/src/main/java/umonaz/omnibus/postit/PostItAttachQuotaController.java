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
import umonaz.omnibus.postit.dto.PostItAttachEligibilityResponse;
import umonaz.omnibus.postit.dto.PostItAttachPurchaseRequest;
import umonaz.omnibus.postit.dto.PostItAttachPurchaseResponse;
import umonaz.omnibus.postit.facade.PostItAttachQuotaFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/postIt")
public class PostItAttachQuotaController implements PostItAttachQuotaControllerSwagger {

    private final PostItAttachQuotaFacade postItAttachQuotaFacade;

    @Override
    @RequestMapping(value = "/eligibility", method = RequestMethod.GET)
    public ApiEntity<PostItAttachEligibilityResponse> requestCheckAttachEligibility(
            @RequestParam(value = "targetUserId") @ValidUUID String targetUserId, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(PostItAttachEligibilityResponse.of(
                postItAttachQuotaFacade.checkEligibility(loginUserId, UUID.fromString(targetUserId))));
    }

    @Override
    @RequestMapping(value = "/purchase", method = RequestMethod.POST)
    public ApiEntity<PostItAttachPurchaseResponse> requestPurchaseExtraAttach(
            @Validated(Create.class) @RequestBody PostItAttachPurchaseRequest purchaseRequest,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(PostItAttachPurchaseResponse.of(postItAttachQuotaFacade.purchaseExtraAttach(
                loginUserId, purchaseRequest.toTargetUserId(), purchaseRequest.paymentId())));
    }
}
