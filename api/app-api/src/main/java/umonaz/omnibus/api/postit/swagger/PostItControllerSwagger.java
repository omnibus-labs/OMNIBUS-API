package umonaz.omnibus.api.postit.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.postit.request.PostItsRequest;
import umonaz.omnibus.api.postit.response.PostItResponse;
import umonaz.omnibus.api.postit.response.PostItResponseDetail;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.support.LoginUser;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "postIt", description = "포스트잇 API")
public interface PostItControllerSwagger {

    @Operation(
            description = "피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임. "
                    + "visibleToPublic(boolean, 생략 시 true)은 의도한 공개 범위를 기록하는 값으로, 저장되고 응답에 그대로 반환된다. "
                    + "false(문 주인에게만 공개)로 생성하려면 인연이면 무료, 비인연이면 유료 권한이 필요하다. "
                    + "주의: 현재 조회 API는 이 값을 필터 조건으로 사용하지 않으므로, false로 만든 포스트잇도 문 조회 시 모두 반환된다. "
                    + "hiddenRanges는 생성 시 optional(미전송·빈 배열 허용).",
            summary = "포스트잇 생성")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "포스트잇 생성 성공",
                content =
                        @Content(
                                schema = @Schema(implementation = PostItResponse.class),
                                examples =
                                        @ExampleObject(
                                                value =
                                                        """
                    {
                      "data": {
                        "id": "550e8400-e29b-41d4-a716-446655440000",
                        "doorOwnerId": "door-uuid",
                        "senderUserId": "author-uuid",
                        "senderUserName": "홍길동",
                        "senderUserProfileImageUrl": "https://...",
                        "content": "안녕하세요!",
                        "color": "PINK",
                        "visibleToPublic": true,
                        "position": { "dx": 0.3, "dy": 0.5 },
                        "hiddenRanges": [{ "start": 0, "end": 3 }],
                        "createdAt": "2026-07-04T13:00:00"
                      },
                      "success": true,
                      "error": null
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 (postIt-003/004)"),
        @ApiResponse(
                responseCode = "403",
                description = "자신의 문에 포스트잇 붙이기 금지(postIt-002), " + "또는 비인연·유료 권한 없이 「문 주인에게만 공개」 요청(postIt-005)")
    })
    ApiEntity<PostItResponse> requestCreatePostIt(
            PostItsRequest postitsRequest, @ValidUUID String id, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "사용자의 문 포스트잇 조회", summary = "사용자 문 ID로 포스트잇 조회")
    ApiEntity<PostItResponseDetail> requestFindPostItForUser(@ValidUUID String id);

    @Operation(
            description = "특정 포스트잇 단건 조회. hiddenRanges(마스킹 구간), position(좌표), doorOwnerId, createdAt 포함",
            summary = "포스트잇 ID로 포스트잇 단건 조회")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "단건 조회 성공",
                content =
                        @Content(
                                schema = @Schema(implementation = PostItResponse.class),
                                examples =
                                        @ExampleObject(
                                                name = "hiddenRanges 있는 경우",
                                                value =
                                                        """
                    {
                      "data": {
                        "id": "550e8400-e29b-41d4-a716-446655440000",
                        "doorOwnerId": "door-uuid",
                        "senderUserId": "author-uuid",
                        "senderUserName": "홍길동",
                        "senderUserProfileImageUrl": "https://...",
                        "content": "안녕하세요!",
                        "color": "PINK",
                        "position": { "dx": 0.3, "dy": 0.5 },
                        "hiddenRanges": [
                          { "start": 0, "end": 3 },
                          { "start": 10, "end": 15 }
                        ],
                        "createdAt": "2026-07-04T13:00:00"
                      },
                      "success": true,
                      "error": null
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "포스트잇을 찾을 수 없음 또는 유효하지 않은 UUID")
    })
    ApiEntity<PostItResponse> requestFindPostIt(@ValidUUID String id);

    @Operation(description = "내 문(My Door)에 붙어있는 포스트잇 보관", summary = "현재 사용자 포스트잇 아이디로 포스트잇 보관")
    ApiEntity<String> requestArchivePostIt(
            @ValidUUID String postitId, @Parameter(hidden = true) @LoginUser Users loginUser);

    @Operation(description = "내 문(My Door)에 붙어있는 특정 포스트잇 패치", summary = "사용자 ID로 포스트잇 패치")
    ApiEntity<PostItResponse> requestPatchPostIt(
            PostItsRequest postitsRequest,
            @ValidUUID String id,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
