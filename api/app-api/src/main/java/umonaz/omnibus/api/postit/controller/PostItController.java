package umonaz.omnibus.api.postit.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.postit.request.PostItsRequest;
import umonaz.omnibus.api.postit.response.PostItResponse;
import umonaz.omnibus.api.postit.response.PostItResponseDetail;
import umonaz.omnibus.api.postit.swagger.PostItControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.postit.service.PostItService;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.support.LoginUser;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/postIt")
public class PostItController implements PostItControllerSwagger {

    private final PostItService postitService;

    @Override
    @RequestMapping(value = "/by-user/{targetUserId}", method = RequestMethod.POST)
    public ApiEntity<PostItResponse> requestCreatePostIt(
            @Validated(Create.class) @RequestBody PostItsRequest postitsRequest,
            @ValidUUID @PathVariable(value = "targetUserId") String ownerId,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(PostItResponse.of(
                postitService.createPostIt(loginUserId.toString(), ownerId, postitsRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/by-user/{doorId}", method = RequestMethod.GET)
    public ApiEntity<PostItResponseDetail> requestFindPostItForUser(
            @ValidUUID @PathVariable(value = "doorId") String id, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(PostItResponseDetail.of(postitService.findPostItsByDoorId(id, loginUserId)));
    }

    @Override
    @RequestMapping(value = "/{postItId}", method = RequestMethod.GET)
    public ApiEntity<PostItResponse> requestFindPostIt(
            @ValidUUID @PathVariable(value = "postItId") String id, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(PostItResponse.of(postitService.findPostIt(id, loginUserId)));
    }

    @Override
    @RequestMapping(value = "/archive/{postItId}", method = RequestMethod.PATCH)
    public ApiEntity<String> requestArchivePostIt(
            @ValidUUID @PathVariable(value = "postItId") String postItId, @LoginUser Users loginUser) {
        postitService.archivePostIt(postItId, loginUser.getDoor().getId().toString());
        return ApiEntity.ok("해당 포스트잇을 보관했어요.");
    }

    @Override
    @RequestMapping(value = "/unarchive/{postItId}", method = RequestMethod.PATCH)
    public ApiEntity<String> requestUnarchivePostIt(
            @ValidUUID @PathVariable(value = "postItId") String postItId, @LoginUser Users loginUser) {
        postitService.unarchivePostIt(postItId, loginUser.getDoor().getId().toString());
        return ApiEntity.ok("해당 포스트잇 보관이 해제되었어요.");
    }

    @Override
    @RequestMapping(value = "/{postItId}", method = RequestMethod.PATCH)
    public ApiEntity<PostItResponse> requestPatchPostIt(
            @Validated(Patch.class) @RequestBody PostItsRequest postitsRequest,
            @ValidUUID @PathVariable(value = "postItId") String postItId,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(
                PostItResponse.of(postitService.patchPostIt(postItId, loginUserId, postitsRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/{postItId}", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeletePostIt(
            @ValidUUID @PathVariable(value = "postItId") String postItId, @LoginToken UUID loginUserId) {
        postitService.deletePostIt(postItId, loginUserId);
        return ApiEntity.ok("포스트잇을 삭제했어요.");
    }
}
