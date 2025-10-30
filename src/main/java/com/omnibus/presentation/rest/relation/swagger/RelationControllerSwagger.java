package com.omnibus.presentation.rest.relation.swagger;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.relation.dto.request.RelationRequest;
import com.omnibus.presentation.rest.relation.dto.response.ConCludedRelationResponse;
import com.omnibus.presentation.rest.relation.dto.response.RelationRequestsResponse;
import com.omnibus.presentation.rest.relation.dto.response.RelationResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;

@Tag(name = "relations", description = "친구(인연) API")
public interface RelationControllerSwagger {

    @Operation(description = "다른 사용자들이 나에게 보낸, 아직 처리되지 않은(pending) 인연 요청 목록을 조회합니다.", summary = "대기중인 인연 요청 목록 조회")
    public ApiEntity<RelationRequestsResponse> requestFindRelations(

        @Parameter(description = "인연 신청 조회 대상 사용자 ID") @VDUD String userId,
        @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
        @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize
    );

    @Operation(description = "내가 맺은 모든 인연 목록을 조회합니다.", summary = "맺은 모든 인연 목록 조회")
    public ApiEntity<ConCludedRelationResponse> requestFindRelationsByConCluded(
        @Parameter(description = "인연 신청 조회 대상 사용자 ID") @VDUD String userId,
        @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.")Integer page,
        @Parameter(description = "한 페이지에 표시할 노드의 개수입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize
    );

    @Operation(description = "다른 사용자에게 인연 맺기를 요청합니다.", summary = "인연 맺기 요청")
    public ApiEntity<RelationResponse> requestCreateRelation( RelationRequest relationRequest);

    @Operation(description = "내가 받은 특정 인연 요청을 거절(삭제)합니다", summary = "인연 요청 삭제")
    public ApiEntity<String> requestDeleteRelation(@VDUD final String relationId);

    @Operation(description = "내가 받은 특정 인연 요청을 수정합니다.", summary = "인연 요청 수정")
    public ApiEntity<RelationResponse> requestPatchRelation(@VDUD  final String relationId, RelationRequest relationRequest);
}
