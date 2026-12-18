package umonaz.omnibus.usercode;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.usercode.dto.UserCodeAvailabilityResponse;
import umonaz.omnibus.usercode.dto.UserCodeConfirmRequest;
import umonaz.omnibus.usercode.dto.UserCodeConfirmResponse;
import umonaz.omnibus.usercode.dto.UserCodePreviewRequest;
import umonaz.omnibus.usercode.dto.UserCodePreviewResponse;
import umonaz.omnibus.usercode.facade.UserCodeFacade;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/account/sign-up/user-code")
public class UserCodeController implements UserCodeControllerSwagger {

    private final UserCodeFacade userCodeService;

    @Override
    @RequestMapping(value = "/preview", method = RequestMethod.POST)
    public ApiEntity<UserCodePreviewResponse> requestPreviewUserCode(
            @LoginToken UUID loginUserId,
            @RequestBody @Validated(Create.class) UserCodePreviewRequest userCodePreviewRequest) {
        return ApiEntity.ok(UserCodePreviewResponse.of(
                userCodeService.previewUserCode(loginUserId, userCodePreviewRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/confirm", method = RequestMethod.POST)
    public ApiEntity<UserCodeConfirmResponse> requestConfirmUserCode(
            @LoginToken UUID loginUserId,
            @RequestBody @Validated(Create.class) UserCodeConfirmRequest userCodeConfirmRequest) {
        return ApiEntity.ok(UserCodeConfirmResponse.of(
                userCodeService.confirmUserCode(loginUserId, userCodeConfirmRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/availability", method = RequestMethod.GET)
    public ApiEntity<UserCodeAvailabilityResponse> requestFindAvailability(
            @RequestParam(value = "prefix") String prefix) {
        return ApiEntity.ok(UserCodeAvailabilityResponse.of(userCodeService.findAvailability(prefix)));
    }
}
