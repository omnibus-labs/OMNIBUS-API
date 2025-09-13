package com.omnibus.web.rest.postit;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.postit.PostitService;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.postit.dto.PostitCreateRequest;
import com.omnibus.web.rest.postit.dto.PostitHiddenRangesUpdateRequest;
import com.omnibus.web.rest.postit.dto.PostitHiddenRangesUpdateResponse;
import com.omnibus.web.rest.postit.dto.PostitResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 포스트잇 관련 API 컨트롤러
 * 포스트잇 생성, 수정, 삭제 등의 엔드포인트를 제공
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "포스트잇 API", description = "문에 붙이는 포스트잇 관련 API")
public class PostitController {
    
    private final PostitService postitService;
    
    /**
     * 포스트잇 생성
     * 피드에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     * 
     * @param userId 포스트잇을 붙일 문 주인의 사용자 ID
     * @param userIdHeader 현재 요청하는 사용자 ID (헤더)
     * @param createRequest 포스트잇 생성 요청 데이터
     * @return 생성된 포스트잇 정보
     */
    @PostMapping("/doors/{userId}/postits")
    @Operation(
        summary = "포스트잇 생성", 
        description = "피드에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "포스트잇 생성 성공",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiEntity.class),
                examples = @ExampleObject(
                    value = """
                    {
                        "success": true,
                        "data": {
                            "id": "550e8400-e29b-41d4-a716-446655440000",
                            "doorOwnerId": "550e8400-e29b-41d4-a716-446655440001",
                            "authorUserId": "550e8400-e29b-41d4-a716-446655440002",
                            "authorUserName": "전우선",
                            "authorUserProfileImageUrl": "https://example.com/profile.jpg",
                            "message": "안녕하세요! 좋은 하루 되세요~",
                            "color": "yellow",
                            "position": {
                                "dx": 0.3,
                                "dy": 0.5
                            },
                            "hiddenRanges": [],
                            "createdAt": "2024-01-01T10:00:00Z"
                        }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "사용자 또는 문을 찾을 수 없음",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                        "success": false,
                        "error": {
                            "code": "NOT_FOUND",
                            "message": "해당 사용자의 문을 찾을 수 없습니다"
                        }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "잘못된 요청 데이터",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                        "success": false,
                        "error": {
                            "code": "BAD_REQUEST",
                            "message": "포스트잇 내용은 필수입니다"
                        }
                    }
                    """
                )
            )
        )
    })
    public ApiEntity<PostitResponse> createPostit(
            @Parameter(description = "포스트잇을 붙일 문 주인의 사용자 ID", required = true, example = "550e8400-e29b-41d4-a716-446655440001")
            @PathVariable String userId,
            
            @Parameter(description = "현재 요청하는 사용자 ID", required = true, example = "550e8400-e29b-41d4-a716-446655440002")
            @RequestHeader("X-User-Id") String userIdHeader,
            
            @Parameter(description = "포스트잇 생성 요청 데이터", required = true)
            @Valid @RequestBody PostitCreateRequest createRequest) {
        
        // TODO: 실제 인증 시스템 구현 시 JWT 토큰에서 사용자 ID 추출
        // 현재는 임시로 통일된 사용자 ID 사용
        String authorUserId = "TEMP_USER_FOR_TESTING";
        
        PostitResponse response = postitService.createPostit(userId, authorUserId, createRequest);
        return ApiEntity.ok(response);
    }
    
    /**
     * 포스트잇 내용 가리기
     * 내가 작성한 포스트잇의 hiddenRanges 정보를 업데이트
     * 
     * @param authorization 포스트잇을 작성한 나의 인증 토큰
     * @param postitId 수정할 포스트잇의 고유 ID
     * @param updateRequest 가려진 텍스트 범위 정보
     * @return 수정된 포스트잇 정보
     */
    @PatchMapping("/postits/{postitId}")
    @Operation(
        summary = "포스트잇 내용 가리기", 
        description = "내가 작성한 포스트잇의 hiddenRanges 정보를 업데이트"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "포스트잇 내용 가리기 성공",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiEntity.class),
                examples = @ExampleObject(
                    value = """
                    {
                        "success": true,
                        "data": {
                            "id": "postit-uuid-that-was-updated",
                            "doorOwnerId": "550e8400-e29b-41d4-a716-446655440001",
                            "authorUserId": "550e8400-e29b-41d4-a716-446655440002",
                            "authorUserName": "전우선",
                            "authorUserProfileImageUrl": "https://example.com/profile.jpg",
                            "message": "안녕하세요! 좋은 하루 되세요~",
                            "color": "yellow",
                            "position": {
                                "dx": 0.3,
                                "dy": 0.5
                            },
                            "hiddenRanges": [
                                {"start": 10, "end": 20}
                            ],
                            "createdAt": "2024-01-01T10:00:00Z",
                            "updatedAt": "2025-08-11T12:06:35Z"
                        }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "포스트잇을 찾을 수 없음",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                        "success": false,
                        "error": {
                            "code": "NOT_FOUND",
                            "message": "해당 포스트잇을 찾을 수 없습니다"
                        }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "권한 없음 - 포스트잇 작성자가 아님",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                        "success": false,
                        "error": {
                            "code": "FORBIDDEN",
                            "message": "포스트잇 작성자만 내용을 가릴 수 있습니다"
                        }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "잘못된 요청 데이터",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                        "success": false,
                        "error": {
                            "code": "BAD_REQUEST",
                            "message": "가려진 범위 목록은 필수입니다"
                        }
                    }
                    """
                )
            )
        )
    })
    public ApiEntity<PostitHiddenRangesUpdateResponse> updatePostitHiddenRanges(
            @Parameter(description = "포스트잇을 작성한 나의 인증 토큰", required = true)
            @RequestHeader("Authorization") String authorization,
            
            @Parameter(description = "수정할 포스트잇의 고유 ID", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String postitId,
            
            @Parameter(description = "가려진 텍스트 범위 정보", required = true)
            @Valid @RequestBody PostitHiddenRangesUpdateRequest updateRequest) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 헤더 값 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 테스트용 사용자 ID (실제 구현 시 토큰에서 추출)
        String tempUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        PostitHiddenRangesUpdateResponse response = postitService.updatePostitHiddenRanges(tempUserId, postitId, updateRequest);
        return ApiEntity.ok(response);
    }
}