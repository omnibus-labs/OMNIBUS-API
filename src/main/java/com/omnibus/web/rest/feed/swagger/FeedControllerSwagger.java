package com.omnibus.web.rest.feed.swagger;

import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.feed.dto.FeedDoorsResponse;
import com.omnibus.web.rest.feed.dto.FeedSequenceResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 피드 컨트롤러 Swagger 인터페이스
 * API 문서화를 위한 어노테이션 정의
 */
@Tag(name = "Feed API", description = "피드 관련 API")
public interface FeedControllerSwagger {
    
    @Operation(
        summary = "피드 조회 (시각 정보)",
        description = "'우주' 화면에 떠다니는 여러 개의 문을 표시하기 위한 가벼운 시각 정보 목록을 조회합니다. " +
                     "이 API는 성능을 위해 최소한의 데이터만 반환합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 피드 데이터를 조회했습니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<FeedDoorsResponse> getDoorsForFeed(
            //@Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
           // @RequestHeader("Authorization") String authorization,
            
            @Parameter(description = "한 번에 가져올 문 개수 (기본값: 50, 최대: 100)", example = "50")
            @RequestParam(value = "limit", required = false) Integer limit
    );
    
    @Operation(
        summary = "피드 순서 조회",
        description = "사용자가 문을 선택했을 때, 앞으로 스와이프할 전체 피드의 순서(사용자 ID 배열)를 받아옵니다. " +
                     "startWithUserId를 전달하면, 해당 ID가 응답 배열의 가장 첫 번째(index: 0)에 위치하게 됩니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 피드 순서를 조회했습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<FeedSequenceResponse> getFeedSequence(
            @Parameter(description = "피드의 시작점이 될 사용자 ID", example = "user-id-pqr")
            @RequestParam(value = "startWithUserId", required = false) String startWithUserId
    );
}