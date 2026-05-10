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

    @Operation(description = "현재 로그인한 사용자의 방에 대한 모든 정보를 조회", summary = "현재 로그인한 사용자 방 조회")
    public ApiEntity<RoomResponse> requestFindMyRoom(@Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "현재 로그인한 사용자 방에 대한 모든 정보를 패치", summary = "현재 로그인한 사용자 방 패치")
    public ApiEntity<RoomResponse> requestPatchMyRoom(
            RoomRequest roomRequest, @Parameter(hidden = true) @LoginToken UUID userId);
}
