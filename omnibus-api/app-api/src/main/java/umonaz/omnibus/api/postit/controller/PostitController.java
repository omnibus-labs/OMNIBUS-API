package umonaz.omnibus.api.postit.controller;

import static umonaz.omnibus.common.CrudGroup.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.api.door.controller.MyDoorController;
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

import org.springframework.web.bind.annotation.RequestMethod;

@RestController
@RequiredArgsConstructor
@RequestMapping("/postit")
public class PostitController implements PostitControllerSwagger{

    private final PostitService postitService;

    @Override
    @RequestMapping(value = "/by-user/{id}", method=RequestMethod.POST)
    public ApiEntity<PostitResponse> requestCreatePostit(@Validated(Create.class) @RequestBody PostitsRequest postitsRequest ,@ValidUUID @PathVariable(value = "id") String ownerId) {
        return ApiEntity.ok(PostitResponse.of(postitService.createPostit(OmnibusTestUser.USER_ID,ownerId, postitsRequest.toCommand())));
    }
    
    @Override
    @RequestMapping(value = "/by-user/{id}", method=RequestMethod.GET)
    public ApiEntity<PostitResponses> requestFindPostitForUser(@ValidUUID @PathVariable(value = "id") String id) {
        return ApiEntity.ok( PostitResponses.of(postitService.findPostitsByUserId(id)) );
    }

    @Override
    @RequestMapping(value = "/{id}", method=RequestMethod.GET)
    public ApiEntity<PostitResponse> requestFindPostit(@ValidUUID @PathVariable(value = "id") String id) {
        return ApiEntity.ok(PostitResponse.of(postitService.findPostit(id)));
    }

    @Override
    @RequestMapping(value = "/{id}", method=RequestMethod.PATCH)
    public ApiEntity<PostitResponse> requestPatchPostit(@Validated(Patch.class) @RequestBody PostitsRequest postitsRequest, @ValidUUID @PathVariable(value = "id") String id) {
        return ApiEntity.ok(PostitResponse.of(postitService.patchPostit(id, postitsRequest.toCommand())));
    }

}
