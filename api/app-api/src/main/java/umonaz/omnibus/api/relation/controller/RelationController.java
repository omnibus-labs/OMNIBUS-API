package umonaz.omnibus.api.relation.controller;

import jakarta.validation.constraints.Min;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.relation.request.RelationPatchRequest;
import umonaz.omnibus.api.relation.request.RelationRequest;
import umonaz.omnibus.api.relation.response.FriendshipsRelationResponse;
import umonaz.omnibus.api.relation.response.RelationReadResponse;
import umonaz.omnibus.api.relation.response.RelationRequestsResponse;
import umonaz.omnibus.api.relation.response.RelationResponse;
import umonaz.omnibus.api.relation.response.RelationTargetUsersResponse;
import umonaz.omnibus.api.relation.swagger.RelationControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.relation.service.RelationService;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/relation")
public class RelationController implements RelationControllerSwagger {

    private final RelationService relationService;

    @Override
    @RequestMapping(value = "/sent", method = RequestMethod.GET)
    public ApiEntity<RelationTargetUsersResponse> requestFindRelationsBySent(
            @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer page,
            @RequestParam(value = "pageSize", required = false, defaultValue = "4")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer pageSize,
            @LoginToken UUID userId) {
        return ApiEntity.ok(RelationTargetUsersResponse.of(
                relationService.findSentRelationRequests(PageRequest.of(page - 1, pageSize), userId)));
    }

    @Override
    @RequestMapping(value = "/received", method = RequestMethod.GET)
    public ApiEntity<RelationRequestsResponse> requestFindRelationsByReceived(
            @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer page,
            @RequestParam(value = "pageSize", required = false, defaultValue = "4")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer pageSize,
            @LoginToken UUID userId) {

        return ApiEntity.ok(RelationRequestsResponse.of(
                relationService.findReceivedRelationRequests(PageRequest.of(page - 1, pageSize), userId),
                relationService.countUnreadReceivedRelationRequests(userId)));
    }

    @Override
    @RequestMapping(value = "/friendships", method = RequestMethod.GET)
    public ApiEntity<FriendshipsRelationResponse> requestFindRelationsByConCluded(
            @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer page,
            @RequestParam(value = "pageSize", required = false, defaultValue = "4")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    Integer pageSize,
            @LoginToken UUID userId) {
        return ApiEntity.ok(FriendshipsRelationResponse.of(
                relationService.findRelationsByConCluded(PageRequest.of(page - 1, pageSize), userId)));
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<RelationResponse> requestCreateRelation(
            @RequestBody @Validated(Create.class) RelationRequest relationRequest, @LoginToken UUID userId) {
        return ApiEntity.ok(RelationResponse.of(relationService.createRelation(userId, relationRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/sent/{relationId}/dismiss", method = RequestMethod.POST)
    public ApiEntity<String> requestDismissSentRelation(
            @ValidUUID @PathVariable(value = "relationId") final String relationId, @LoginToken UUID userId) {
        relationService.dismissSentRelation(relationId, userId);
        return ApiEntity.ok("보낸 요청을 목록에서 숨김 처리하였습니다.");
    }

    @Override
    @RequestMapping(value = "/received/{relationId}/read", method = RequestMethod.POST)
    public ApiEntity<RelationReadResponse> requestReadReceivedRelation(
            @ValidUUID @PathVariable(value = "relationId") final String relationId, @LoginToken UUID userId) {
        return ApiEntity.ok(RelationReadResponse.of(relationService.markReceivedRelationAsRead(relationId, userId)));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteRelation(
            @ValidUUID @PathVariable(value = "id") final String relationId, @LoginToken UUID userId) {
        relationService.deleteRelation(relationId, userId);
        return ApiEntity.ok("삭제를 완료하였습니다.");
    }

    /**
     * 사용자 검증 로직 추가 필요 (현재는 테스트 유저로 고정) - 추후 인증/인가 로직이 추가되면 해당 로직과 연동하여 사용자 검증을 수행해야 함
     */
    @Override
    @RequestMapping(value = "/{relationId}", method = RequestMethod.PATCH)
    public ApiEntity<RelationResponse> requestPatchRelation(
            @ValidUUID @PathVariable(value = "relationId") final String relationId,
            @RequestBody @Validated(Patch.class) RelationPatchRequest relationPatchRequest,
            @LoginToken UUID userId) {
        return ApiEntity.ok(RelationResponse.of(
                relationService.patchRelation(relationId, userId, relationPatchRequest.toCommand())));
    }
}
