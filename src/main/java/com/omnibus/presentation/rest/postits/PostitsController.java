package com.omnibus.presentation.rest.postits;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.omnibus.application.postits.facade.PostitsFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.door.MyDoorController;
import com.omnibus.presentation.rest.postits.dto.request.PostitsRequest;
import com.omnibus.presentation.rest.postits.dto.response.PostitsResponse;
import com.omnibus.presentation.rest.postits.swagger.PostitsControllerSwagger;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMethod;

@RestController
@RequiredArgsConstructor
@RequestMapping("/postits")
public class PostitsController implements PostitsControllerSwagger{

    private final PostitsFacade postitsFacade;

    @Override
    @RequestMapping(value = "/by-user/{id}", method=RequestMethod.POST)
    public ApiEntity<PostitsResponse> requestCreatePostit(@Validated(Create.class) @RequestBody PostitsRequest postitsRequest ,@VDUD @PathVariable(value = "id") String ownerId) {
        return ApiEntity.ok(PostitsResponse.of(postitsFacade.createPostit(MyDoorController.TEST_USER_ID,ownerId, postitsRequest)));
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
        return ApiEntity.ok(PostitsResponse.of(postitsFacade.patchPostit(id, postitsRequest)));
    }

}
