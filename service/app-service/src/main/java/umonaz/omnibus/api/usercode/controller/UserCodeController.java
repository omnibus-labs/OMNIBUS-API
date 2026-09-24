package umonaz.omnibus.api.usercode.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.usercode.request.UserCodeConfirmRequest;
import umonaz.omnibus.api.usercode.request.UserCodePreviewRequest;
import umonaz.omnibus.api.usercode.response.UserCodeAvailabilityResponse;
import umonaz.omnibus.api.usercode.response.UserCodeConfirmResponse;
import umonaz.omnibus.api.usercode.response.UserCodePreviewResponse;
import umonaz.omnibus.api.usercode.swagger.UserCodeControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.usercode.facade.UserCodeFacade;

/**
 * 회원가입 고유번호 API.
 *
 * <p>NICE 본인인증으로 토큰이 발급된 뒤, PIN 설정 이전 단계에서 쓰인다. 회원가입 흐름에 속하므로 {@code /api} 가 아니라 {@code /account}
 * 아래에 둔다. 인증은 {@code SecurityConfig} 의 기본 정책(permitAll 목록 외 전부 authenticated)이 강제한다.
 */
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
