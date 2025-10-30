package com.omnibus.presentation.rest.postits.swagger;

import java.util.List;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.postits.dto.request.PostitsRequest;
import com.omnibus.presentation.rest.postits.dto.response.PostitsResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "postit", description = "포스트잇 API")
public interface PostitsControllerSwagger {

    @Operation(description = "피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임", summary = "포스트잇 생성")
    public ApiEntity<PostitsResponse> requestCreatePostit( PostitsRequest postitsRequest ,@VDUD String id);

    @Operation(description = "사용자의 문 포스트잇 조회", summary = "사용자 ID로 포스트잇 조회")
    public ApiEntity<List<PostitsResponse>> requestFindPostitForUser(@VDUD String id);

    @Operation(description = "특정 포스트잇 조회", summary = "포스트잇 ID로 포스트잇 조회")
    public ApiEntity<PostitsResponse> requestFindPostit(@VDUD String id);

    @Operation(description = "내 문(My Door)에 붙어있는 특정 포스트잇 패치", summary = "사용자 ID로 포스트잇 패치")
    public ApiEntity<PostitsResponse> requestPatchPostit(PostitsRequest postitsRequest, @VDUD String id);
}
