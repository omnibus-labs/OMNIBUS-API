package umonaz.omnibus.api.room.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.room.request.RoomRequest;
import umonaz.omnibus.api.room.response.RoomResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@Tag(name = "myRoom", description = "내 방 API")
public interface MyRoomControllerSwagger {

    @Operation(
            description = "현재 로그인한 사용자의 방에 대한 모든 정보를 조회한다. 방문 권한(visitPermission)이 함께 내려간다."
                    + " 아직 방이 없으면 이 조회가 방을 만들며, 기본값은 PRIVATE_ONLY(나만 보기)다.",
            summary = "현재 로그인한 사용자 방 조회")
    public ApiEntity<RoomResponse> requestFindMyRoom(@Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(
            description = "현재 로그인한 사용자 방을 부분 수정한다. 보낸 필드만 반영되므로 방문 권한만 바꾸려면 visitPermission 하나만 보내면 된다."
                    + " visitPermission: OPEN_TO_ALL(모두 개방) / INYEON_ONLY(인연에게만) / PRIVATE_ONLY(나만 보기, 기본값)",
            summary = "현재 로그인한 사용자 방 패치")
    public ApiEntity<RoomResponse> requestPatchMyRoom(
            RoomRequest roomRequest, @Parameter(hidden = true) @LoginToken UUID userId);
}
