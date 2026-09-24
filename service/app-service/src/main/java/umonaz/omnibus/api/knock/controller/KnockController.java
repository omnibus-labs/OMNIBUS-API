package umonaz.omnibus.api.knock.controller;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.knock.request.KnockRequest;
import umonaz.omnibus.api.knock.response.KnockEligibilityResponse;
import umonaz.omnibus.api.knock.response.KnockNotificationResponse;
import umonaz.omnibus.api.knock.response.KnockResultResponse;
import umonaz.omnibus.api.knock.response.VisitAccessResponse;
import umonaz.omnibus.api.knock.swagger.KnockControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.knock.facade.KnockFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/knocks")
public class KnockController implements KnockControllerSwagger {

    private final KnockFacade knockFacade;

    @Override
    @RequestMapping(value = "/eligibility", method = RequestMethod.GET)
    public ApiEntity<KnockEligibilityResponse> requestCheckKnockEligibility(
            @RequestParam(value = "targetUserId") @ValidUUID String targetUserId, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(
                KnockEligibilityResponse.of(knockFacade.checkEligibility(loginUserId, UUID.fromString(targetUserId))));
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<KnockResultResponse> requestKnock(
            @LoginToken UUID loginUserId, @RequestBody @Validated(Create.class) KnockRequest knockRequest) {
        return ApiEntity.ok(KnockResultResponse.of(
                knockFacade.knock(loginUserId, knockRequest.toTargetUserId(), knockRequest.paymentId())));
    }

    @Override
    @RequestMapping(value = "/received", method = RequestMethod.GET)
    public ApiEntity<List<KnockNotificationResponse>> requestFindReceivedKnocks(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(knockFacade.findReceivedKnocks(loginUserId).stream()
                .map(KnockNotificationResponse::of)
                .toList());
    }

    @Override
    @RequestMapping(value = "/{knockNotificationId}/grant", method = RequestMethod.POST)
    public ApiEntity<KnockNotificationResponse> requestGrantVisit(
            @PathVariable(value = "knockNotificationId") @ValidUUID String knockNotificationId,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(
                KnockNotificationResponse.of(knockFacade.grant(loginUserId, UUID.fromString(knockNotificationId))));
    }

    @Override
    @RequestMapping(value = "/granted", method = RequestMethod.GET)
    public ApiEntity<List<KnockNotificationResponse>> requestFindVisitGrants(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(knockFacade.findVisitGrants(loginUserId).stream()
                .map(KnockNotificationResponse::of)
                .toList());
    }

    @Override
    @RequestMapping(value = "/{knockNotificationId}", method = RequestMethod.DELETE)
    public ApiEntity<Void> requestDeleteKnockNotification(
            @PathVariable(value = "knockNotificationId") @ValidUUID String knockNotificationId,
            @LoginToken UUID loginUserId) {
        knockFacade.deleteNotification(loginUserId, UUID.fromString(knockNotificationId));
        return ApiEntity.ok();
    }

    @Override
    @RequestMapping(value = "/visit-access", method = RequestMethod.GET)
    public ApiEntity<VisitAccessResponse> requestCheckVisitAccess(
            @RequestParam(value = "doorOwnerUserId") @ValidUUID String doorOwnerUserId, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(
                VisitAccessResponse.of(knockFacade.checkVisitAccess(loginUserId, UUID.fromString(doorOwnerUserId))));
    }
}
