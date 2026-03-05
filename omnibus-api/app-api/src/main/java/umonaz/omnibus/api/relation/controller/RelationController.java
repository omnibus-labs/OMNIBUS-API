package umonaz.omnibus.api.relation.controller;

import static umonaz.omnibus.common.CrudGroup.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.api.door.controller.MyDoorController;
import umonaz.omnibus.api.relation.request.RelationRequest;
import umonaz.omnibus.api.relation.response.response.FriendshipsRelationResponse;
import umonaz.omnibus.api.relation.response.response.RelationRequestsResponse;
import umonaz.omnibus.api.relation.response.response.RelationResponse;
import umonaz.omnibus.api.relation.swagger.RelationControllerSwagger;
import umonaz.omnibus.relation.service.RelationService;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/relations")
public class RelationController implements RelationControllerSwagger{

    private final RelationService relationService;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<RelationRequestsResponse> requestFindRelations(
        @RequestParam(value = "userId", required = true) @ValidUUID String userId,
        @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
        @RequestParam(value = "pageSize", required = false, defaultValue = "4") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize
    ){
        return ApiEntity.ok(RelationRequestsResponse.of(relationService.findRelations(PageRequest.of(page -1 , pageSize), userId)));
    }

    @Override
    @RequestMapping(value = "/friendships", method = RequestMethod.GET)
    public ApiEntity<FriendshipsRelationResponse> requestFindRelationsByConCluded(
        @RequestParam(value = "userId", required = true) @ValidUUID String userId,
        @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")Integer page,
        @RequestParam(value = "pageSize", required = false, defaultValue = "4") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize
    ){
        return ApiEntity.ok(FriendshipsRelationResponse.of(relationService.findRelationsByConCluded(PageRequest.of(page -1, pageSize), userId)));
    }

    @Override
    @RequestMapping( method = RequestMethod.POST)
    public ApiEntity<RelationResponse> requestCreateRelation(@RequestBody @Validated(Create.class) RelationRequest relationRequest){
        return ApiEntity.ok(RelationResponse.of(relationService.createRelation(MyDoorController.TEST_USER_ID,relationRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteRelation(@ValidUUID @PathVariable(value = "id") final String relationId){
        relationService.deleteRelation(relationId);
        return ApiEntity.ok("삭제를 완료하였습니다.");
    }

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.PATCH)
    public ApiEntity<RelationResponse> requestPatchRelation(@ValidUUID @PathVariable(value = "id") final String relationId,@RequestBody @Validated(Patch.class) RelationRequest relationRequest){
        return ApiEntity.ok(RelationResponse.of(relationService.patchRelation(relationId,relationRequest.toCommand())));
    }

}
