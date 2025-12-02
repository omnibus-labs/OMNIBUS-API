package umonaz.omnibus.postits.controller;


import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.controller.MyDoorController;
import umonaz.omnibus.global.annotation.VDUD;
import umonaz.omnibus.global.response.ApiEntity;
import umonaz.omnibus.postits.facade.PostitsFacade;
import umonaz.omnibus.postits.request.PostitsRequest;
import umonaz.omnibus.postits.response.PostitsResponse;
import umonaz.omnibus.postits.swagger.PostitsControllerSwagger;
import org.springframework.web.bind.annotation.RequestMethod;
import static umonaz.omnibus.global.group.CrudGroup.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/postits")
public class PostitsController implements PostitsControllerSwagger{

    private final PostitsFacade postitsFacade;

    @Override
    @RequestMapping(value = "/by-user/{id}", method=RequestMethod.POST)
    public ApiEntity<PostitsResponse> requestCreatePostit(@Validated(Create.class) @RequestBody PostitsRequest postitsRequest ,@VDUD @PathVariable(value = "id") String ownerId) {
        return ApiEntity.ok(PostitsResponse.of(postitsFacade.createPostit(MyDoorController.TEST_USER_ID,ownerId, postitsRequest.toCommand())));
    }
    
    @Override
    @RequestMapping(value = "/by-user/{id}", method=RequestMethod.GET)
    public ApiEntity<List<PostitsResponse>> requestFindPostitForUser(@VDUD @PathVariable(value = "id") String id) {
        return ApiEntity.ok(postitsFacade.findPostits(id).stream().map(PostitsResponse::of).toList());
    }

    @Override
    @RequestMapping(value = "/{id}", method=RequestMethod.GET)
    public ApiEntity<PostitsResponse> requestFindPostit(@VDUD @PathVariable(value = "id") String id) {
        return ApiEntity.ok(PostitsResponse.of(postitsFacade.findPostit(id)));
    }

    @Override
    @RequestMapping(value = "/{id}", method=RequestMethod.PATCH)
    public ApiEntity<PostitsResponse> requestPatchPostit(@Validated(Patch.class) @RequestBody PostitsRequest postitsRequest, @VDUD @PathVariable(value = "id") String id) {
        return ApiEntity.ok(PostitsResponse.of(postitsFacade.patchPostit(id, postitsRequest.toCommand())));
    }

}
