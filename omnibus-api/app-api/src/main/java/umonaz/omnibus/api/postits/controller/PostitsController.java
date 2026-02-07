package umonaz.omnibus.api.postits.controller;

import static umonaz.omnibus.common.CrudGroup.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.api.door.controller.MyDoorController;
import umonaz.omnibus.api.postits.request.PostitsRequest;
import umonaz.omnibus.api.postits.response.PostitResponse;
import umonaz.omnibus.api.postits.response.PostitResponses;
import umonaz.omnibus.api.postits.swagger.PostitsControllerSwagger;
import umonaz.omnibus.postits.facade.PostitFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

import org.springframework.web.bind.annotation.RequestMethod;

@RestController
@RequiredArgsConstructor
@RequestMapping("/postits")
public class PostitsController implements PostitsControllerSwagger{

    private final PostitFacade postitsFacade;

    @Override
    @RequestMapping(value = "/by-user/{id}", method=RequestMethod.POST)
    public ApiEntity<PostitResponse> requestCreatePostit(@Validated(Create.class) @RequestBody PostitsRequest postitsRequest ,@ValidUUID @PathVariable(value = "id") String ownerId) {
        return ApiEntity.ok(PostitResponse.of(postitsFacade.createPostit(MyDoorController.TEST_USER_ID,ownerId, postitsRequest.toCommand())));
    }
    
    @Override
    @RequestMapping(value = "/by-user/{id}", method=RequestMethod.GET)
    public ApiEntity<PostitResponses> requestFindPostitForUser(@ValidUUID @PathVariable(value = "id") String id) {
        return ApiEntity.ok( PostitResponses.of(postitsFacade.findPostitsByUserId(id)) );
    }

    @Override
    @RequestMapping(value = "/{id}", method=RequestMethod.GET)
    public ApiEntity<PostitResponse> requestFindPostit(@ValidUUID @PathVariable(value = "id") String id) {
        return ApiEntity.ok(PostitResponse.of(postitsFacade.findPostit(id)));
    }

    @Override
    @RequestMapping(value = "/{id}", method=RequestMethod.PATCH)
    public ApiEntity<PostitResponse> requestPatchPostit(@Validated(Patch.class) @RequestBody PostitsRequest postitsRequest, @ValidUUID @PathVariable(value = "id") String id) {
        return ApiEntity.ok(PostitResponse.of(postitsFacade.patchPostit(id, postitsRequest.toCommand())));
    }

}
