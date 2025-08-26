package com.omnibus.controller.swagger;

import org.springframework.web.bind.annotation.RequestHeader;

import com.omnibus.dto.ApiEntity;
import com.omnibus.dto.door.MyDoorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 내 문(My Door) 컨트롤러 Swagger 인터페이스
 * API 문서화를 위한 어노테이션 정의
 */
@Tag(name = "My Door API", description = "내 문 관련 API")
public interface MyDoorControllerSwagger {
    
    @Operation(
        summary = "내 문(My Door) 정보 조회",
        description = "현재 로그인한 사용자의 문에 대한 모든 정보를 조회합니다. " +
                     "문 주인의 기본 정보, 인연 여부, 페인트/손잡이 인덱스, " +
                     "사인 아이템, 낙서, 포스트잇, 광고 정보와 소유한 아이템 목록을 포함합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 내 문 정보를 조회했습니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "404", description = "해당 사용자의 문을 찾을 수 없습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<MyDoorResponse> getMyDoor(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization
    );
}