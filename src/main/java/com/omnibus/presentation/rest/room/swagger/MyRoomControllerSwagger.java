package com.omnibus.presentation.rest.room.swagger;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.presentation.rest.room.dto.request.RoomRequest;
import com.omnibus.presentation.rest.room.dto.response.RoomResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "myRoom", description = "내 방 API")
public interface MyRoomControllerSwagger {

    @Operation(description = "현재 로그인한 사용자의 방에 대한 모든 정보를 조회", summary = "현재 로그인한 사용자 방 조회")
    public ApiEntity<RoomResponse> requestFindMyRoom();

    @Operation(description = "현재 로그인한 사용자 방에 대한 모든 정보를 패치", summary = "현재 로그인한 사용자 방 패치")
    public ApiEntity<RoomResponse> requestPatchMyRoom(RoomRequest roomRequest);
}
