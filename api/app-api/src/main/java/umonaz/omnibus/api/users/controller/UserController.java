package umonaz.omnibus.api.users.controller;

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
import umonaz.omnibus.api.users.request.DeleteUserRequest;
import umonaz.omnibus.api.users.response.OnboardResponse;
import umonaz.omnibus.api.users.response.UserResponse;
import umonaz.omnibus.api.users.swagger.UserControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Delete;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.users.facade.UserFacade;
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
    public ApiEntity<OnboardResponse> requestEnrollUser(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(OnboardResponse.of(userService.enrollUser(loginUserId)));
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
