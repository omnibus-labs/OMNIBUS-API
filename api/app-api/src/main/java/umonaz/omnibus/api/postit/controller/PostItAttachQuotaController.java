package umonaz.omnibus.api.postit.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.postit.request.PostItAttachPurchaseRequest;
import umonaz.omnibus.api.postit.response.PostItAttachEligibilityResponse;
import umonaz.omnibus.api.postit.response.PostItAttachPurchaseResponse;
import umonaz.omnibus.api.postit.swagger.PostItAttachQuotaControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.postit.facade.PostItAttachQuotaFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

/**
 * 포스트잇 일일 작성 한도의 사전 확인과 「추가 작성 1회」 구매 엔드포인트.
 *
 * <p>포스트잇 CRUD 와 컨트롤러를 나눈 것은 다루는 자원이 포스트잇이 아니라 작성 기회이기 때문이다. 「문 주인에게만 공개」 권한을
 * {@code PostItOwnerOnlyController} 로 나눈 것과 같은 이유다.
 */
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
