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
                    + "<b>일일 작성 한도</b> — 비인연은 문 주인 한 명당 KST 하루 1회 무료이고, 그 뒤로는 그 문에 산 "
                    + "「추가 작성 1회」 크레딧이 있어야 한다. 둘 다 없으면 postIt-010(403)이고, 앱은 구매 다이얼로그를 띄운 뒤 "
                    + "POST /api/postIt/purchase 로 크레딧을 적립하고 같은 요청을 다시 보내면 된다. 인연이면 한도가 없다. "
                    + "작성 전 확인은 GET /api/postIt/eligibility 를 쓴다(필수 아님). "
                    + "쓴 기회는 포스트잇을 지워도 돌아오지 않는다.<br><br>"
                    + "visibleToPublic(boolean, 생략 시 true)으로 공개 범위를 지정한다. "
                    + "<b>false(문 주인에게만 공개)는 인연이면 무료, 비인연이면 유료 권한 1회분이 필요하다.</b> "
                    + "비인연이 권한 없이 false 로 보내면 postIt-005(403)이고, 앱은 이때 구매 다이얼로그를 띄운 뒤 "
                    + "POST /api/postIt/owner-only/purchase 로 권한을 적립하고 같은 요청을 다시 보내면 된다. "
                    + "권한은 1회 소비형이라 이 저장이 성공하면 하나가 차감된다(인연의 문에 쓸 때는 차감되지 않는다). "
                    + "작성 전 확인은 GET /api/postIt/owner-only/eligibility 를 쓴다. "
                    + "false로 생성된 포스트잇은 이후 조회 API에서 문 주인과 작성자에게만 반환된다. "
                    + "hiddenRanges는 생성 시 optional(미전송·빈 배열 허용).<br><br>"
                    + "positionRequest 의 dx, dy 는 문 영역 기준 상대 좌표이고 <b>포스트잇의 좌상단 모서리</b>를 "
                    + "가리킨다. 허용 범위는 0.0 ~ 0.95 이며(1.0 이 아니다) 벗어나면 400 이다. "
                    + "1.0 이면 포스트잇 몸통이 통째로 문 밖에 놓이는데, 붙인 뒤 위치를 옮길 수 있는 사람은 "
                    + "문 주인뿐이고 화면 밖으로 나가면 그마저도 잡을 수 없어 되돌릴 방법이 없다.",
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
                description = "자신의 문에 포스트잇 붙이기 금지(postIt-002), "
                        + "차단한 상대이거나 나를 차단한 상대의 문(postIt-008), "
                        + "비인연·유료 권한 없이 「문 주인에게만 공개」 요청(postIt-005), "
                        + "또는 비인연이 오늘 이 문의 무료 1회를 쓰고 크레딧도 없음(postIt-010)")
    })
    ApiEntity<PostItResponse> requestCreatePostIt(
            PostItsRequest postitsRequest, @ValidUUID String id, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(
            description = "사용자의 문 포스트잇 조회. "
                    + "「문 주인에게만 공개」(visibleToPublic=false)인 포스트잇은 문 주인과 작성자에게만 포함되며, 그 외 조회자에게는 목록에서 제외된다.<br><br>"
                    + "active·archived 각 항목에 visibleToPublic 이 함께 내려간다. "
                    + "My Door 는 이 목록으로 그리므로, 이 값으로 포스트잇마다 공개 범위를 표시한다.",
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

    @Operation(
            description = "보관함에 있는 포스트잇을 다시 활성 목록으로 되돌린다. 문 주인만 자기 문의 포스트잇을 되돌릴 수 있다.<br><br>"
                    + "이미 활성 상태인 포스트잇에 다시 요청해도 성공으로 응답한다(보관 API 와 동일). "
                    + "성공 뒤 GET /api/postIt/by-user/{doorId} 를 다시 부르면 해당 포스트잇이 archived 에서 active 로 옮겨져 있다.",
            summary = "현재 사용자 포스트잇 아이디로 포스트잇 보관 해제")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "보관 해제 성공"),
        @ApiResponse(responseCode = "400", description = "내 문에 없는 포스트잇이거나 유효하지 않은 UUID(postIt-001)")
    })
    ApiEntity<String> requestUnarchivePostIt(
            @ValidUUID String postItId, @Parameter(hidden = true) @LoginUser Users loginUser);

    @Operation(
            description = "포스트잇 수정. 전달한 필드만 반영되고, 생략한 필드는 기존 값이 유지된다.<br><br>"
                    + "<b>호출자에 따라 고칠 수 있는 필드가 다르다.</b><br>"
                    + "· <b>작성자</b> — message, color, visibleToPublic, hiddenRanges. "
                    + "positionRequest 를 보내면 postIt-006(403) 이다. "
                    + "위치는 붙일 때 한 번 정해지고, 그 뒤로는 문 주인만 옮긴다. "
                    + "남의 문에 붙인 사람이 나중에 자리를 바꾸면 문 주인이 정리해 둔 배치가 흐트러지기 때문이다.<br>"
                    + "· <b>문 주인</b>(자기 문에 붙은 남의 포스트잇) — positionRequest 만. "
                    + "My Door 에서 드래그로 옮기는 경로다. 다른 필드를 함께 보내면 postIt-007(403) 이다. "
                    + "내용·색·공개 범위는 쓴 사람의 것이라 문 주인이 대신 고칠 수 없다.<br>"
                    + "· <b>그 외</b> — postIt-001. 없는 것으로 취급한다.<br><br>"
                    + "positionRequest 의 dx, dy 는 문 영역 기준 상대 좌표이며 생성 API 와 같다. "
                    + "<b>포스트잇의 좌상단 모서리</b>를 가리키므로 허용 범위는 0.0 ~ 0.95 다(1.0 이 아니다). "
                    + "1.0 이면 포스트잇 몸통이 통째로 문 밖에 놓이는데, 화면 밖으로 나가면 문 주인도 잡아서 "
                    + "끌 수 없어 되돌릴 방법이 없다. 가장자리에 일부 걸치는 것과 포스트잇끼리 겹치는 것은 그대로 허용한다. "
                    + "바꿀 값을 하나도 담지 않은 요청은 아무것도 고치지 않고 200 으로 돌아온다.<br><br>"
                    + "visibleToPublic 으로 공개 범위도 변경할 수 있다(작성자만). "
                    + "생략하면 기존 공개 범위가 그대로 유지되므로, 다른 필드만 고칠 때 비공개 설정이 풀리지 않는다.<br>"
                    + "전체 공개 → 「문 주인에게만 공개」로 바꾸는 경우 생성과 완전히 같은 규칙을 쓴다 — "
                    + "인연이면 무료, 비인연이면 유료 권한 1회분이 차감되고 없으면 postIt-005(403)다. "
                    + "이미 「문 주인에게만 공개」인 포스트잇에 같은 값을 다시 보내는 것은 권한을 다시 확인하지 않으므로 "
                    + "<b>내용만 고치는 수정에는 권한이 차감되지 않는다.</b><br><br>"
                    + "hiddenRanges(본문 가림 구간)는 보낸 목록으로 통째로 바뀐다. "
                    + "<b>빈 배열은 「가림을 전부 지운다」는 뜻</b>이고, 필드를 생략하면 기존 가림이 그대로 남는다. "
                    + "가릴 것이 없다는 뜻으로 매번 빈 배열을 보내면 작성자가 지정한 가림이 지워지니, "
                    + "가리기를 건드리지 않을 때는 필드를 빼야 한다.",
            summary = "포스트잇 수정 (작성자: 내용·색·공개 범위 / 문 주인: 위치)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "수정 성공"),
        @ApiResponse(responseCode = "400", description = "포스트잇을 찾을 수 없거나 권한 없음, 또는 잘못된 요청(postIt-001)"),
        @ApiResponse(
                responseCode = "403",
                description = "작성자가 위치를 옮기려 함(postIt-006), 문 주인이 위치 외 필드를 보냄(postIt-007), "
                        + "비인연·유료 권한 없이 「문 주인에게만 공개」로 변경 요청(postIt-005)")
    })
    ApiEntity<PostItResponse> requestPatchPostIt(
            PostItsRequest postitsRequest,
            @ValidUUID String id,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "포스트잇을 완전히 삭제한다. 보관(PATCH /archive)과 달리 되돌릴 수 없다.<br><br>"
                    + "문 주인은 자기 문에 붙은 포스트잇을 작성자와 무관하게 지울 수 있고, "
                    + "작성자는 남의 문에 붙인 자기 포스트잇을 지울 수 있다. 그 외 제3자에게는 미존재(postIt-001)로 응답한다. "
                    + "존재 여부 자체를 감추기 위해 권한 없음도 같은 코드로 내려간다.<br><br>"
                    + "보관(archived) 상태인 포스트잇도 같은 경로로 삭제한다. "
                    + "성공 뒤 GET /api/postIt/by-user/{doorId} 를 다시 부르면 active·archived 어느 쪽에도 남지 않는다.<br><br>"
                    + "여러 건은 클라이언트가 ID 마다 순차 호출한다(보관 API 와 동일). 일괄 삭제 경로는 두지 않는다.",
            summary = "포스트잇 ID로 포스트잇 삭제")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "삭제 성공",
                content =
                        @Content(
                                schema = @Schema(implementation = String.class),
                                examples =
                                        @ExampleObject(
                                                value =
                                                        """
                    {
                      "data": "포스트잇을 삭제했어요.",
                      "success": true,
                      "error": null
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "포스트잇을 찾을 수 없거나 삭제 권한 없음, 또는 유효하지 않은 UUID(postIt-001)")
    })
    ApiEntity<String> requestDeletePostIt(
            @ValidUUID String postItId, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
