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
                    + "visibleToPublic(boolean, 생략 시 true)으로 공개 범위를 지정한다. "
                    + "false(문 주인에게만 공개)로 생성하려면 인연이면 무료, 비인연이면 유료 권한이 필요하다. "
                    + "false로 생성된 포스트잇은 이후 조회 API에서 문 주인과 작성자에게만 반환된다. "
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

    @Operation(
            description = "사용자의 문 포스트잇 조회. "
                    + "「문 주인에게만 공개」(visibleToPublic=false)인 포스트잇은 문 주인과 작성자에게만 포함되며, 그 외 조회자에게는 목록에서 제외된다.",
            summary = "사용자 문 ID로 포스트잇 조회")
    ApiEntity<PostItResponseDetail> requestFindPostItForUser(
            @ValidUUID String id, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(
            description = "특정 포스트잇 단건 조회. hiddenRanges(마스킹 구간), position(좌표), doorOwnerId, createdAt 포함. "
                    + "「문 주인에게만 공개」(visibleToPublic=false)인 포스트잇은 문 주인과 작성자만 조회할 수 있고, "
                    + "그 외 조회자에게는 존재 여부를 감추기 위해 미존재(postIt-001)와 동일하게 응답한다.",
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
        @ApiResponse(responseCode = "400", description = "포스트잇을 찾을 수 없음, 조회 권한 없음(비공개 포스트잇), 또는 유효하지 않은 UUID")
    })
    ApiEntity<PostItResponse> requestFindPostIt(
            @ValidUUID String id, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "내 문(My Door)에 붙어있는 포스트잇 보관", summary = "현재 사용자 포스트잇 아이디로 포스트잇 보관")
    ApiEntity<String> requestArchivePostIt(
            @ValidUUID String postitId, @Parameter(hidden = true) @LoginUser Users loginUser);

    @Operation(description = "내 문(My Door)에 붙어있는 특정 포스트잇 패치", summary = "사용자 ID로 포스트잇 패치")
    ApiEntity<PostItResponse> requestPatchPostIt(
            PostItsRequest postitsRequest,
            @ValidUUID String id,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
