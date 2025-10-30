package com.omnibus.presentation.rest.relation;

import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.omnibus.application.relation.facade.RelationFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.infrastructure.common.CrudGroup.Create;
import com.omnibus.infrastructure.common.CrudGroup.Patch;
import com.omnibus.presentation.rest.door.MyDoorController;
import com.omnibus.presentation.rest.relation.dto.request.RelationRequest;
import com.omnibus.presentation.rest.relation.dto.response.ConCludedRelationResponse;
import com.omnibus.presentation.rest.relation.dto.response.RelationRequestsResponse;
import com.omnibus.presentation.rest.relation.dto.response.RelationResponse;
import com.omnibus.presentation.rest.relation.swagger.RelationControllerSwagger;

import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/relations")
public class RelationController implements RelationControllerSwagger{

    private final RelationFacade relationFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<RelationRequestsResponse> requestFindRelations(
        @RequestParam(value = "userId", required = true) @VDUD String userId,
        @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
        @RequestParam(value = "pageSize", required = false, defaultValue = "4") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize
    ){
        return ApiEntity.ok(RelationRequestsResponse.of(relationFacade.findRelations(PageRequest.of(page -1 , pageSize), userId)));
    }

    @Override
    @RequestMapping(value = "/concluded", method = RequestMethod.GET)
    public ApiEntity<ConCludedRelationResponse> requestFindRelationsByConCluded(
        @RequestParam(value = "userId", required = true) @VDUD String userId,
        @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")Integer page,
        @RequestParam(value = "pageSize", required = false, defaultValue = "4") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize
    ){
        return ApiEntity.ok(ConCludedRelationResponse.of(relationFacade.findRelationsByConCluded(PageRequest.of(page -1, pageSize), userId)));
    }

    @Override
    @RequestMapping( method = RequestMethod.POST)
    public ApiEntity<RelationResponse> requestCreateRelation(@RequestBody @Validated(Create.class) RelationRequest relationRequest){
        return ApiEntity.ok(RelationResponse.of(relationFacade.createRelation(MyDoorController.TEST_USER_ID,relationRequest)));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteRelation(@VDUD @PathVariable(value = "id") final String relationId){
        relationFacade.deleteRelation(relationId);
        return ApiEntity.ok("삭제를 완료하였습니다.");
    }

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.PATCH)
    public ApiEntity<RelationResponse> requestPatchRelation(@VDUD @PathVariable(value = "id") final String relationId,@RequestBody @Validated(Patch.class) RelationRequest relationRequest){
        return ApiEntity.ok(RelationResponse.of(relationFacade.patchRelation(relationId,relationRequest)));
    }

}
