package com.omnibus.web.rest.items.swagger;

import java.util.List;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.items.dto.RoomItemRequest;
import com.omnibus.web.rest.items.dto.RoomItemResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "RoomItem", description = "RoomItem 관련 로직을 처리합니다.")
public interface RoomItemControllerSwagger {


    @Operation(description = "모든 아이템을 조회합니다.", summary = "모든 엔티티 조회")
    public ApiEntity<List<RoomItemResponse>> requestFindRoomItems();

    @Operation(description = "아이템을 조회합니다.", summary = "ID로 조회")
    public ApiEntity<RoomItemResponse> requestFindRoomItem(String id);

    @Operation(description = "더미데이터를 생성합니다(DB 저장됨).", summary = "ID로 더미데이터 생성")
    public ApiEntity<RoomItemResponse> requestCreateDummyRoomItem(@Parameter(description = "Interior_item(ID)", required = true) String id);

    @Operation(description = "아이템을 저장합니다.", summary = "엔티티 저장")
    public ApiEntity<RoomItemResponse> requestCreateRoomItem(RoomItemRequest roomItemRequest);

    @Operation(description = "아이템을 수정합니다.", summary = "엔티티 수정")
    public ApiEntity<RoomItemResponse> requestUpdateRoomItem(RoomItemRequest roomItemRequest);

    @Operation(description = "아이템을 패치합니다.", summary = "엔티티 패치")
    public ApiEntity<RoomItemResponse> requestPatchRoomItem(String id, RoomItemRequest roomItemRequest);

    @Operation(description = "아이템을 삭제합니다.", summary = "ID로 삭제")
    public ApiEntity<String> requestDelteRoomItem(String id);

    @Operation(description = "아이템을 전체 삭제합니다.", summary = "(테스트 경우에만 사용)")
    public ApiEntity<String> requestDelteAllRoomItems();
}
