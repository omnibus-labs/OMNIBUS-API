package com.omnibus.presentation.rest.door.swagger;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.door.constant.DoorSortBy;
import com.omnibus.presentation.rest.door.dto.response.DoorResponse;
import com.omnibus.presentation.rest.door.dto.response.PageDoorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "door", description = "문 API")
public interface DoorControllerSwagger {

    @Operation(description = "문을 조회합니다.", summary = "ID로 문 조회")
    public ApiEntity<DoorResponse> requestFindDoor(@VDUD  String doorId);

    @Operation(description = "문을 조회합니다.", summary = "유저 ID로 문 조회")
    public ApiEntity<DoorResponse> requestFindDoorForUser(@VDUD String userId);

    @Operation(description = "모든 문을 페이징 조회합니다.", summary = "문 페이징 조회")
    public ApiEntity<PageDoorResponse> requestFindDoors(  
        @Parameter(description = "요청할 페이지 번호입니다.")
        Integer page,
        @Parameter(description = "한 페이지에 표시할 노드의 개수(문의 개수)입니다.")
        Integer size,
        @Parameter(description = "노드 목록의 정렬 기준입니다. 필수 여부: 선택 (Optional), 기본값: latest")
        DoorSortBy sort);
}
