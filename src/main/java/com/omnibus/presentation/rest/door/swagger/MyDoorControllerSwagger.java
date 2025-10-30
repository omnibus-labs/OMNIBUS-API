package com.omnibus.presentation.rest.door.swagger;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.door.dto.request.DoorRequest;
import com.omnibus.presentation.rest.door.dto.response.DoorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "myDoor", description = "내 문 API")
public interface MyDoorControllerSwagger {

    @Operation(description = "현재 로그인한 사용자의 문에 대한 모든 정보를 조회", summary = "현재 로그인한 사용자 문 조회")
    public ApiEntity<DoorResponse> requestFindMyDoor();

    @Operation(description = "현재 로그인한 사용자 계정 변경(테스트 용)", summary = "현재 로그인한 사용자 계정 변경(삭제 예정)")
    public ApiEntity<String> requestChangeUser( @VDUD String userId);

    @Operation(description = "현재 로그인한 사용자 문에 대한 모든 정보를 패치", summary = "현재 로그인한 사용자 문 패치")
    public ApiEntity<DoorResponse> requestPatchMyDoor( DoorRequest doorRequest);
}

