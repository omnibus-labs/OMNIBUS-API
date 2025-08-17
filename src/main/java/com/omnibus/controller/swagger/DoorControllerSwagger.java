package com.omnibus.controller.swagger;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.omnibus.dto.ApiEntity;
import com.omnibus.dto.door.DoorDetailResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 문 컨트롤러 Swagger 인터페이스
 * API 문서화를 위한 어노테이션 정의
 */
@Tag(name = "Door API", description = "문 관련 API")
public interface DoorControllerSwagger {
    
    @Operation(
        summary = "피드 상세 정보 조회",
        description = "피드에서 특정 사용자의 문에 대한 모든 상세 정보를 조회합니다. " +
                     "문 주인의 기본 정보와 함께 문에 부착된 낙서, 포스트잇, 광고 정보를 포함합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 문 상세 정보를 조회했습니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "404", description = "해당 사용자의 문을 찾을 수 없습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<DoorDetailResponse> getDoorDetailByUserId(
            @Parameter(description = "조회하는 사람(나)의 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization,
            
            @Parameter(description = "조회할 문 주인의 사용자 ID", required = true, example = "door-owner-uuid")
            @PathVariable("userId") String userId
    );
}