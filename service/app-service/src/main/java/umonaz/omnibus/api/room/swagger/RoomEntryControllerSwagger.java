package umonaz.omnibus.api.room.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.room.response.RoomEntryResponse;
import umonaz.omnibus.api.room.response.RoomResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "rooms", description = "타인 방 API")
public interface RoomEntryControllerSwagger {

    @Operation(
            description = "피드에서 문 손잡이를 누른 시점에 대상 사용자의 방문 권한을 서버 기준으로 다시 판단한다."
                    + " 목록 응답은 캐시·페이지네이션으로 스냅샷이 낡을 수 있어, 입장 직전 이 API 로 최신 판단을 받는다."
                    + " canEnter 가 false 면 reasonCode 로 안내 문구를 고른다"
                    + "(FORBIDDEN_NOT_INYEON: 인연에게만, FORBIDDEN_PRIVATE: 나만 보기).",
            summary = "타인 방 입장 가능 여부 조회")
    public ApiEntity<RoomEntryResponse> requestCheckRoomEntry(
            @ValidUUID String targetUserId, @Parameter(hidden = true) @LoginToken UUID viewerUserId);

    @Operation(
            description = "대상 사용자의 방 데이터(벽·바닥·소품)를 내려준다. 응답 형태는 GET /api/myRoom 과 같아 클라이언트가 같은 모델을 쓴다."
                    + " 입장 판정을 서버가 다시 하므로 entry-eligibility 응답을 믿고 호출해도 되고, 이 API 하나만 호출해도 된다."
                    + " 방문 권한에 막혀도 노크로 받은 방문 허가(GET /api/knocks/visit-access)가 살아 있으면 데이터를 내려준다."
                    + " 막히면 403 이며 errorCode 는 entry-eligibility 의 reasonCode 와 같은 값이다."
                    + " 아직 방을 만들지 않은 사용자는 「나만 보기」로 보므로 주인 자신이나 노크 허가를 받은 뷰어만 통과한다."
                    + " 통과했다면 404 가 아니라 roomId 가 빈 빈 방을 돌려준다. 여기서 404 를 내면 두 API 의 결론이 어긋난다."
                    + " 이 조회가 성공한 순간이 방 주인의 조회수 1회다(같은 방문자·같은 날짜는 1회, KST 기준)."
                    + " 주인이 자기 방을 이 API 로 열면 세지 않는다. 조회수 자체는 GET /api/myRoom 응답에만 실린다.",
            summary = "타인 방 조회")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "방 조회 성공",
                content =
                        @Content(
                                schema = @Schema(implementation = RoomResponse.class),
                                examples =
                                        @ExampleObject(
                                                value =
                                                        """
                    {
                      "data": {
                        "roomId": "550e8400-e29b-41d4-a716-446655440000",
                        "userName": "홍길동",
                        "userCode": "APPLE-0042",
                        "profileImageUrl": "https://...",
                        "visitPermission": "PRIVATE_ONLY",
                        "currentWall": { },
                        "currentFloor": { },
                        "props": [ ]
                      },
                      "success": true,
                      "error": null
                    }
                    """))),
        @ApiResponse(responseCode = "403", description = "인연에게만 공개(FORBIDDEN_NOT_INYEON), 또는 나만 보기(FORBIDDEN_PRIVATE)")
    })
    public ApiEntity<RoomResponse> requestFindRoom(
            @ValidUUID String targetUserId, @Parameter(hidden = true) @LoginToken UUID viewerUserId);
}
