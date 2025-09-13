package com.omnibus.web.rest.obituary.swagger;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.obituary.dto.ObituaryContactCountResponse;
import com.omnibus.web.rest.obituary.dto.ObituaryContactCreateRequest;
import com.omnibus.web.rest.obituary.dto.ObituaryContactListResponse;
import com.omnibus.web.rest.obituary.dto.ObituaryContactResponse;
import com.omnibus.web.rest.obituary.dto.ObituaryContactUpdateRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 부고 연락처 컨트롤러 Swagger 인터페이스
 * API 문서화를 위한 어노테이션 정의
 */
@Tag(name = "Obituary Contact API", description = "부고 연락처 관련 API")
public interface ObituaryContactControllerSwagger {
    
    @Operation(
        summary = "부고 연락처 추가",
        description = "나의 부고 연락처 목록에 새로운 연락처를 추가합니다. " +
                     "phoneNumber와 targetUserId 중 하나는 반드시 입력해야 합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 부고 연락처를 추가했습니다."),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터입니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "404", description = "대상 사용자를 찾을 수 없습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<ObituaryContactResponse> createObituaryContact(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization,
            
            @Parameter(description = "부고 연락처 생성 요청 정보", required = true)
            @RequestBody ObituaryContactCreateRequest request
    );
    
    @Operation(
        summary = "부고 연락처 목록 조회",
        description = "내가 등록한 모든 부고 연락처 목록을 조회합니다. " +
                     "최신 등록 순으로 정렬되어 반환됩니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 부고 연락처 목록을 조회했습니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<ObituaryContactListResponse> getObituaryContacts(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization
    );
    
    @Operation(
        summary = "부고 연락처 수정",
        description = "기존에 등록된 부고 연락처의 정보를 수정합니다. " +
                     "본인이 등록한 연락처만 수정 가능하며, phoneNumber와 targetUserId 중 하나는 반드시 입력해야 합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 부고 연락처를 수정했습니다."),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터입니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "403", description = "해당 부고 연락처에 대한 권한이 없습니다."),
        @ApiResponse(responseCode = "404", description = "부고 연락처를 찾을 수 없습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<ObituaryContactResponse> updateObituaryContact(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization,
            
            @Parameter(description = "수정할 부고 연락처 ID", required = true, example = "contact-uuid-123")
            @PathVariable("contactId") String contactId,
            
            @Parameter(description = "부고 연락처 수정 요청 정보", required = true)
            @RequestBody ObituaryContactUpdateRequest request
    );
    
    @Operation(
        summary = "부고 연락처 삭제",
        description = "나의 부고 연락처 목록에서 특정 연락처를 삭제합니다. " +
                     "본인이 등록한 연락처만 삭제 가능합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 부고 연락처를 삭제했습니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "403", description = "해당 부고 연락처에 대한 권한이 없습니다."),
        @ApiResponse(responseCode = "404", description = "부고 연락처를 찾을 수 없습니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<Void> deleteObituaryContact(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization,
            
            @Parameter(description = "삭제할 부고 연락처 ID", required = true, example = "contact-uuid-123")
            @PathVariable("contactId") String contactId
    );
    
    @Operation(
        summary = "부고 연락처 개수 조회",
        description = "내가 등록한 부고 연락처의 총 개수를 조회합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "성공적으로 부고 연락처 개수를 조회했습니다."),
        @ApiResponse(responseCode = "401", description = "인증되지 않은 사용자입니다."),
        @ApiResponse(responseCode = "500", description = "서버 내부 오류가 발생했습니다.")
    })
    ApiEntity<ObituaryContactCountResponse> getObituaryContactCount(
            @Parameter(description = "사용자 인증 토큰", required = true, example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String authorization
    );
}