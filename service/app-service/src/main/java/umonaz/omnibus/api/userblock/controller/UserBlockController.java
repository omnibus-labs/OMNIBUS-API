package umonaz.omnibus.api.userblock.controller;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.userblock.request.UserBlockRequest;
import umonaz.omnibus.api.userblock.response.BlockedUserResponse;
import umonaz.omnibus.api.userblock.swagger.UserBlockControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.userblock.facade.UserBlockFacade;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/users/me/blocks")
public class UserBlockController implements UserBlockControllerSwagger {

    private final UserBlockFacade userBlockFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<BlockedUserResponse>> requestFindBlockedUsers(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(userBlockFacade.findBlockedUsers(loginUserId).stream()
                .map(BlockedUserResponse::of)
                .toList());
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<BlockedUserResponse> requestBlockUser(
            @LoginToken UUID loginUserId, @RequestBody @Validated(Create.class) UserBlockRequest userBlockRequest) {
        return ApiEntity.ok(
                BlockedUserResponse.of(userBlockFacade.block(loginUserId, userBlockRequest.toBlockedUserId())));
    }

    @Override
    @RequestMapping(value = "/{blockedUserId}", method = RequestMethod.DELETE)
    public ApiEntity<Void> requestUnblockUser(
            @PathVariable(value = "blockedUserId") @ValidUUID String blockedUserId, @LoginToken UUID loginUserId) {
        userBlockFacade.unblock(loginUserId, UUID.fromString(blockedUserId));
        return ApiEntity.ok();
    }
}
