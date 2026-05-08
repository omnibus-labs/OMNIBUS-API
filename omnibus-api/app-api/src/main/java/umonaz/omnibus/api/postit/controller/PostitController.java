package umonaz.omnibus.api.postit.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.postit.request.PostitsRequest;
import umonaz.omnibus.api.postit.response.PostitResponse;
import umonaz.omnibus.api.postit.response.PostitResponses;
import umonaz.omnibus.api.postit.swagger.PostitControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.common.OmnibusTestUser;
import umonaz.omnibus.postit.service.PostitService;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/postit")
public class PostitController implements PostitControllerSwagger {

    private final PostitService postitService;

    @Override
    @RequestMapping(value = "/by-user/{targetUserId}", method = RequestMethod.POST)
    public ApiEntity<PostitResponse> requestCreatePostit(
            @Validated(Create.class) @RequestBody PostitsRequest postitsRequest,
            @ValidUUID @PathVariable(value = "targetUserId") String ownerId) {
        return ApiEntity.ok(PostitResponse.of(
                postitService.createPostit(OmnibusTestUser.USER_ID.toString(), ownerId, postitsRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/by-user/{doorId}", method = RequestMethod.GET)
    public ApiEntity<PostitResponses> requestFindPostitForUser(@ValidUUID @PathVariable(value = "doorId") String id) {
        return ApiEntity.ok(PostitResponses.of(postitService.findPostitsByDoorId(id)));
    }

    @Override
    @RequestMapping(value = "/{postitId}", method = RequestMethod.GET)
    public ApiEntity<PostitResponse> requestFindPostit(@ValidUUID @PathVariable(value = "postitId") String id) {
        return ApiEntity.ok(PostitResponse.of(postitService.findPostit(id)));
    }

    @Override
    @RequestMapping(value = "/{postitId}/{doorId}", method = RequestMethod.PATCH)
    public ApiEntity<String> requestArchivePostit(
            @ValidUUID @PathVariable(value = "postitId") String postitId,
            @ValidUUID @PathVariable(value = "doorId") String doorId) {
        postitService.archivePostit(postitId, doorId);
        return ApiEntity.ok("해당 포스트잇을 보관했어요.");
    }

    @Override
    @RequestMapping(value = "/{userId}", method = RequestMethod.PATCH)
    public ApiEntity<PostitResponse> requestPatchPostit(
            @Validated(Patch.class) @RequestBody PostitsRequest postitsRequest,
            @ValidUUID @PathVariable(value = "userId") String id) {
        return ApiEntity.ok(PostitResponse.of(postitService.patchPostit(id, postitsRequest.toCommand())));
    }
}
