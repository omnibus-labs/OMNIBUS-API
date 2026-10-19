package umonaz.omnibus.users;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.common.CrudGroup.Delete;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.users.dto.DeleteUserRequest;
import umonaz.omnibus.users.dto.LockPasswordPatchRequest;
import umonaz.omnibus.users.dto.LockPasswordRequest;
import umonaz.omnibus.users.dto.LockPasswordStatusResponse;
import umonaz.omnibus.users.dto.OnboardRequest;
import umonaz.omnibus.users.dto.OnboardResponse;
import umonaz.omnibus.users.dto.UserMePatchRequest;
import umonaz.omnibus.users.dto.UserMeResponse;
import umonaz.omnibus.users.dto.UserResponse;
import umonaz.omnibus.users.dto.UserSettingsPatchRequest;
import umonaz.omnibus.users.dto.UserSettingsResponse;
import umonaz.omnibus.users.facade.UserFacade;
import umonaz.omnibus.users.support.ConsentContexts;
import umonaz.omnibus.validator.ValidUUID;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/users")
public class UserController implements UserControllerSwagger {

    private final UserFacade userService;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<UserResponse>> requestFindUsers() {
        return ApiEntity.ok(
                userService.findUsers().stream().map(UserResponse::of).toList());
    }

    @Override
    @RequestMapping(value = "/feed/sequence", method = RequestMethod.GET)
    public ApiEntity<List<UserResponse>> requestFeedUsers(
            @RequestParam(value = "userId", required = true) @ValidUUID String userId,
            @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer page,
            @RequestParam(value = "pageSize", required = false, defaultValue = "4")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer pageSize) {
        return ApiEntity.ok(userService.findUsers(userId, PageRequest.of(page - 1, pageSize)).stream()
                .map(UserResponse::of)
                .toList());
    }

    @Override
    @RequestMapping(value = "/{userId}", method = RequestMethod.GET)
    public ApiEntity<UserResponse> requestFindUser(@PathVariable("userId") @ValidUUID String userId) {
        return ApiEntity.ok(UserResponse.of(userService.findUser(userId)));
    }

    @Override
    @RequestMapping(value = "/me/onboard", method = RequestMethod.POST)
    public ApiEntity<OnboardResponse> requestEnrollUser(
            @LoginToken UUID loginUserId,
            // body 누락은 required=true 로 두면 HttpMessageNotReadableException -> 500 이 된다.
            // 동의 없는 가입 시도는 400 이어야 하므로 null 을 받아 UseCase 의 필수 동의 검증(USER-010)으로 넘긴다.
            @RequestBody(required = false) @Validated(Create.class) OnboardRequest onboardRequest,
            HttpServletRequest request) {
        return ApiEntity.ok(OnboardResponse.of(userService.enrollUser(
                loginUserId, onboardRequest == null ? null : onboardRequest.toCommand(ConsentContexts.from(request)))));
    }

    @Override
    @RequestMapping(value = "/me", method = RequestMethod.GET)
    public ApiEntity<UserMeResponse> requestFindMyProfile(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(UserMeResponse.ofMy(userService.findMyProfile(loginUserId)));
    }

    @Override
    @RequestMapping(value = "/me", method = RequestMethod.PATCH)
    public ApiEntity<UserMeResponse> requestPatchMyProfile(
            @LoginToken UUID loginUserId, @RequestBody @Validated(Patch.class) UserMePatchRequest userMePatchRequest) {
        return ApiEntity.ok(
                UserMeResponse.ofMy(userService.patchMyProfileImage(loginUserId, userMePatchRequest.toAssetId())));
    }

    @Override
    @RequestMapping(value = "/me/settings", method = RequestMethod.GET)
    public ApiEntity<UserSettingsResponse> requestFindMySettings(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(UserSettingsResponse.of(userService.findUserSetting(loginUserId)));
    }

    @Override
    @RequestMapping(value = "/me/settings", method = RequestMethod.PATCH)
    public ApiEntity<UserSettingsResponse> requestPatchMySettings(
            @LoginToken UUID loginUserId,
            @RequestBody @Validated(Patch.class) UserSettingsPatchRequest userSettingsPatchRequest,
            HttpServletRequest request) {
        return ApiEntity.ok(UserSettingsResponse.of(userService.patchUserSetting(
                loginUserId, userSettingsPatchRequest.toCommand(ConsentContexts.from(request)))));
    }

    @Override
    @RequestMapping(value = "/me/lock-password", method = RequestMethod.GET)
    public ApiEntity<LockPasswordStatusResponse> requestFindMyLockPassword(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(LockPasswordStatusResponse.of(userService.hasLockPassword(loginUserId)));
    }

    @Override
    @RequestMapping(value = "/me/lock-password", method = RequestMethod.POST)
    public ApiEntity<Void> requestRegisterLockPassword(
            @LoginToken UUID loginUserId, @RequestBody @Validated LockPasswordRequest lockPasswordRequest) {
        userService.registerLockPassword(loginUserId, lockPasswordRequest.password());
        return ApiEntity.ok();
    }

    @Override
    @RequestMapping(value = "/me/lock-password/verify", method = RequestMethod.POST)
    public ApiEntity<Void> requestVerifyLockPassword(
            @LoginToken UUID loginUserId, @RequestBody @Validated LockPasswordRequest lockPasswordRequest) {
        userService.verifyLockPassword(loginUserId, lockPasswordRequest.password());
        return ApiEntity.ok();
    }

    @Override
    @RequestMapping(value = "/me/lock-password", method = RequestMethod.PATCH)
    public ApiEntity<Void> requestChangeLockPassword(
            @LoginToken UUID loginUserId, @RequestBody @Validated LockPasswordPatchRequest lockPasswordPatchRequest) {
        userService.changeLockPassword(
                loginUserId, lockPasswordPatchRequest.currentPassword(), lockPasswordPatchRequest.newPassword());
        return ApiEntity.ok();
    }

    @Override
    @RequestMapping(value = "/me", method = RequestMethod.DELETE)
    public ApiEntity<Void> requestWithdrawUser(
            @LoginToken UUID loginUserId,
            @RequestBody @Validated(Delete.class) DeleteUserRequest deleteUserRequest,
            HttpServletRequest request) {
        userService.withdrawUser(loginUserId);
        SecurityContextHolder.clearContext();
        Optional.ofNullable(request.getSession(false)).ifPresent(HttpSession::invalidate);
        return ApiEntity.ok();
    }
}
