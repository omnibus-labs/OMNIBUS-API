package umonaz.omnibus.api.relation.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import umonaz.omnibus.api.relation.request.RelationPatchRequest;
import umonaz.omnibus.api.relation.request.RelationRequest;
import umonaz.omnibus.api.relation.response.FriendshipsRelationResponse;
import umonaz.omnibus.api.relation.response.RelationRequestsResponse;
import umonaz.omnibus.api.relation.response.RelationResponse;
import umonaz.omnibus.api.relation.response.RelationTargetUsersResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "relations", description = "친구(관계) API")
public interface RelationControllerSwagger {

    @Operation(description = "다른 사용자들이 나에게 보낸, 아직 처리되지 않은(pending) 친구 요청 목록을 조회합니다.", summary = "받은 친구 요청 목록 조회")
    public ApiEntity<RelationRequestsResponse> requestFindRelationsByReceived(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "내가 다른 사용자에게 보낸, 아직 처리되지 않은(pending) 친구 요청 목록을 조회합니다.", summary = "보낸 친구 요청 목록 조회")
    public ApiEntity<RelationTargetUsersResponse> requestFindRelationsBySent(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID userIdUuid);

    @Operation(description = "모든 친구 목록을 조회합니다.", summary = "모든 친구 목록 조회")
    public ApiEntity<FriendshipsRelationResponse> requestFindRelationsByConCluded(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "다른 사용자에게 친구를 요청합니다.", summary = "친구  요청")
    public ApiEntity<RelationResponse> requestCreateRelation(
            RelationRequest relationRequest, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "내가 받은 특정 친구 요청을 거절(삭제)합니다", summary = "친구 삭제")
    public ApiEntity<String> requestDeleteRelation(@ValidUUID final String relationId, final UUID userId);

    @Operation(description = "받은 친구 요청을 수락하거나 거절합니다", summary = "친구 수락 또는 거절")
    public ApiEntity<RelationResponse> requestPatchRelation(
            @ValidUUID final String relationId,
            RelationPatchRequest relationPatchRequest,
            @Parameter(hidden = true) @LoginToken UUID userId);
}
