package com.omnibus.presentation.rest.door_decoration.swagger;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;
import com.omnibus.presentation.rest.door_decoration.dto.response.ListDoorDecorationResponse;
import com.omnibus.presentation.rest.door_decoration.dto.response.nested.DoorDecorationResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "door-decoration", description = "문 꾸미기 API")
public interface DoorDecorationControllerSwagger {

    @Operation(description = "모든 문 꾸미기 도구를 조회합니다.", summary = "모든 문 꾸미기 도구 조회")
    public ApiEntity<ListDoorDecorationResponse> requestFindAllDoorDecorations();

    @Operation(description = "문 꾸미기 도구를 조회합니다.", summary = "ID로 문 꾸미기 도구 조회")
    public ApiEntity<DoorDecorationResponse> requestFindDoorDecoration(String id);

    @Operation(description = "문 꾸미기 도구를 생성합니다\n(type은 PAINT, SIGN, HANDLE 중 1)", summary = "문 꾸미기 도구 생성")
    public ApiEntity<DoorDecorationResponse> requestCreateDoorDecoration(DoorDecorationRequest decorationRequest);

    @Operation(description = "문 꾸미기 도구를 패치합니다.", summary = "문 꾸미기 도구 패치")
    public ApiEntity<DoorDecorationResponse> requestPatchDoorDecoration(String id, DoorDecorationPatchRequest decorationReques);

    @Operation(description = "특정 문 꾸미기 도구를 삭제합니다.", summary = "ID로 문 꾸미기 도구 삭제")
    public ApiEntity<String> requestDeleteDoorDecoration(String id);
 
    @Operation(description = "모든 문 꾸미기 도구를 삭제합니다.", summary = "모든 문 꾸미기 도구 삭제")
    public ApiEntity<String> requestDeleteDoorDecorations();
}
