package umonaz.omnibus.api.obituary.controller;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.obituary.request.ObituaryContactCreateRequest;
import umonaz.omnibus.api.obituary.response.ObituaryContactCountResponse;
import umonaz.omnibus.api.obituary.response.ObituaryContactResponse;
import umonaz.omnibus.api.obituary.swagger.ObituaryContactControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.obituary.facade.ObituaryContactFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/users/me/obituary-contacts")
public class ObituaryContactController implements ObituaryContactControllerSwagger {

    private final ObituaryContactFacade obituaryContactFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<ObituaryContactResponse>> requestFindObituaryContacts(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(obituaryContactFacade.findContacts(loginUserId).stream()
                .map(ObituaryContactResponse::of)
                .toList());
    }

    @Override
    @RequestMapping(value = "/count", method = RequestMethod.GET)
    public ApiEntity<ObituaryContactCountResponse> requestCountObituaryContacts(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(ObituaryContactCountResponse.of(obituaryContactFacade.countContacts(loginUserId)));
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<ObituaryContactResponse> requestAddObituaryContact(
            @LoginToken UUID loginUserId,
            @RequestBody @Validated(Create.class) ObituaryContactCreateRequest obituaryContactCreateRequest) {
        return ApiEntity.ok(ObituaryContactResponse.of(obituaryContactFacade.add(
                loginUserId,
                obituaryContactCreateRequest.toName(),
                obituaryContactCreateRequest.toPhoneNumber(),
                obituaryContactCreateRequest.toUserCode())));
    }

    @Override
    @RequestMapping(value = "/{contactId}", method = RequestMethod.DELETE)
    public ApiEntity<Void> requestDeleteObituaryContact(
            @PathVariable(value = "contactId") @ValidUUID String contactId, @LoginToken UUID loginUserId) {
        obituaryContactFacade.delete(loginUserId, UUID.fromString(contactId));
        return ApiEntity.ok();
    }
}
