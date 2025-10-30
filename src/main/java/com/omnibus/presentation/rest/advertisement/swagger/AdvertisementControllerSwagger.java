package com.omnibus.presentation.rest.advertisement.swagger;

import org.springframework.http.ResponseEntity;

import com.omnibus.presentation.rest.advertisement.dto.AdvertisementDeleteRequest;
import com.omnibus.presentation.rest.advertisement.dto.AdvertisementPositionUpdateRequest;
import com.omnibus.presentation.rest.advertisement.dto.AdvertisementPositionUpdateResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 광고 전단지 API Swagger 문서 인터페이스
 */
@Tag(name = "Advertisement", description = "광고 전단지 관리 API")
public interface AdvertisementControllerSwagger {

    @Operation(
        summary = "광고 전단지 위치 수정",
        description = "내 문(My Door)에 붙어있는 특정 광고 전단지의 위치만 수정합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "위치 수정 성공",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AdvertisementPositionUpdateResponse.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "position": {
                        "dx": 0.75,
                        "dy": 0.2
                      }
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "잘못된 요청 (유효하지 않은 좌표값 등)",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "error": "좌표는 0.0과 1.0 사이의 값이어야 합니다"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "인증 실패",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "error": "유효하지 않은 Authorization 헤더입니다"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "권한 없음 (다른 사용자의 광고)",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "error": "해당 광고를 수정할 권한이 없습니다"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "광고를 찾을 수 없음",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "error": "광고를 찾을 수 없습니다"
                    }
                    """
                )
            )
        )
    })
    ResponseEntity<AdvertisementPositionUpdateResponse> updateAdvertisementPosition(
        @Parameter(
            name = "doorAdId",
            description = "위치를 수정할 광고의 고유 ID",
            required = true,
            example = "123e4567-e89b-12d3-a456-426614174000"
        )
        String doorAdId,

        @Parameter(
            name = "Authorization",
            description = "사용자 인증 토큰 (Bearer {Token} 형식)",
            required = true,
            example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        )
        String authorization,

        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "새로 적용할 위치 정보",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AdvertisementPositionUpdateRequest.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "position": {
                        "dx": 0.75,
                        "dy": 0.2
                      }
                    }
                    """
                )
            )
        )
        AdvertisementPositionUpdateRequest request
    );

    @Operation(
        summary = "광고 전단지 삭제",
        description = "사용자가 애드몹(AdMob) 리워드 광고 시청을 완료한 후, 특정 광고 전단지를 삭제합니다. " +
                     "문 종류(내 문/다른 사람 문)에 상관없이 동작합니다."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "삭제 성공 (본문 없음)"
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "잘못된 요청 (유효하지 않은 리워드 토큰 등)",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "error": "InvalidRewardToken",
                      "message": "The provided reward token is invalid or has expired."
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "인증 실패",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "error": "유효하지 않은 Authorization 헤더입니다"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "광고를 찾을 수 없음",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                    {
                      "error": "광고를 찾을 수 없습니다"
                    }
                    """
                )
            )
        )
    })
    ResponseEntity<Void> deleteAdvertisement(
        @Parameter(
            name = "doorAdId",
            description = "삭제할 광고의 고유 ID",
            required = true,
            example = "123e4567-e89b-12d3-a456-426614174000"
        )
        String doorAdId,

        @Parameter(
            name = "Authorization",
            description = "광고를 시청하고 삭제를 요청하는 사용자의 인증 토큰 (Bearer {Token} 형식)",
            required = true,
            example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        )
        String authorization,

        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "리워드 토큰 정보",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AdvertisementDeleteRequest.class),
                examples = @ExampleObject(
                    value = """
                    {
                      "rewardToken": "valid_reward_token_from_admob"
                    }
                    """
                )
            )
        )
        AdvertisementDeleteRequest request
    );
}