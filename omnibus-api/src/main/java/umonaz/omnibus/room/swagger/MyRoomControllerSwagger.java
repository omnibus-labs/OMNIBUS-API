package umonaz.omnibus.room.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.global.response.ApiEntity;
import umonaz.omnibus.room.request.RoomRequest;
import umonaz.omnibus.room.response.RoomResponse;

@Tag(name = "myRoom", description = "내 방 API")
public interface MyRoomControllerSwagger {

    @Operation(description = "현재 로그인한 사용자의 방에 대한 모든 정보를 조회", summary = "현재 로그인한 사용자 방 조회")
    public ApiEntity<RoomResponse> requestFindMyRoom();

    @Operation(description = "현재 로그인한 사용자 방에 대한 모든 정보를 패치", summary = "현재 로그인한 사용자 방 패치")
    public ApiEntity<RoomResponse> requestPatchMyRoom(RoomRequest roomRequest);
}
