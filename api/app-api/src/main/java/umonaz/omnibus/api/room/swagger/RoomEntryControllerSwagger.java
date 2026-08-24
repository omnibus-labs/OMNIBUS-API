package umonaz.omnibus.api.room.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.room.response.RoomEntryResponse;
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
}
