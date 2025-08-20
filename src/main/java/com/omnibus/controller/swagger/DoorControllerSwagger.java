package com.omnibus.controller.swagger;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.omnibus.dto.ApiEntity;
import com.omnibus.dto.door.DecorationItemsResponse;
import com.omnibus.dto.door.DoorDecorationUpdateRequest;
import com.omnibus.dto.door.DoorDetailResponse;
import com.omnibus.dto.doodle.DoodleUpdateRequest;
import com.omnibus.dto.doodle.DoodleUpdateResponse;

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
    
    @Operation(
        summary = "문 꾸미기 아이템 목록 조회",
        description = "문 꾸미기 UI에 필요한 모든 선택 가능 아이템(패턴, 손잡이 등)의 목록을 조회합니다. " +
                     "활성화된 아이템만 반환되며, 가격 순으로 정렬됩니다 (무료 → 유료 순)."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 꾸미기 아이템 목록을 조회했습니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<DecorationItemsResponse> getDecorationItems(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization
    );
    
    @Operation(
        summary = "내 문(My Door) 정보 조회",
        description = "현재 로그인한 사용자의 문에 대한 모든 정보를 조회합니다. " +
                     "문 주인의 기본 정보와 함께 문에 부착된 낙서, 포스트잇, 광고 정보를 포함합니다. " +
                     "토큰에서 사용자 ID를 추출하여 해당 사용자의 문을 조회합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 내 문 정보를 조회했습니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "404", description = "해당 사용자의 문을 찾을 수 없습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<DoorDetailResponse> getMyDoorDetail(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization
    );
    
    @Operation(
        summary = "내 문 꾸미기 수정",
        description = "내 문의 기본 꾸미기 정보(색상, 패턴, 손잡이)를 업데이트합니다. " +
                     "모든 필드는 선택사항이며, 제공된 필드만 업데이트됩니다. " +
                     "patternId나 handleId가 null이면 해당 아이템이 제거됩니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 문 꾸미기를 수정했습니다."),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터입니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "404", description = "해당 사용자의 문이나 패턴/손잡이를 찾을 수 없습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<DoorDetailResponse> updateMyDoorDecoration(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization,
            
            @Parameter(description = "수정할 꾸미기 정보", required = true)
            @RequestBody DoorDecorationUpdateRequest updateRequest
    );
    
    @Operation(
        summary = "낙서 생성·수정",
        description = "피드(Feed)에서 보이는 다른 사용자의 문에 낙서를 생성한 뒤, " +
                     "해당 문의 전체 최신 낙서 데이터로 덮어씁니다. " +
                     "서버는 클라이언트가 보내준 최종 doodleLines 배열을 받아 " +
                     "데이터베이스의 doodles_json 컬럼에 통째로 덮어쓰기만 합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 낙서를 업데이트했습니다."),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터입니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "404", description = "해당 사용자의 문을 찾을 수 없습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<DoodleUpdateResponse> updateDoodles(
            @Parameter(description = "행위자(낙서하는 사람/지우는 사람)의 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization,
            
            @Parameter(description = "문 주인의 사용자 ID", required = true, example = "M8X9K3")
            @PathVariable("userId") String userId,
            
            @Parameter(description = "최종적으로 저장될 문의 전체 낙서 데이터 배열", required = true)
            @RequestBody DoodleUpdateRequest request
    );
}