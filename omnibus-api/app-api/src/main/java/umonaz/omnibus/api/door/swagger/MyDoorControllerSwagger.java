package umonaz.omnibus.api.door.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.api.door.request.door.DoorRequest;
import umonaz.omnibus.api.door.response.door.DoorResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

import java.util.UUID;

@Tag(name = "myDoor", description = "내 문 API")
public interface MyDoorControllerSwagger {

    @Operation(description = "현재 로그인한 사용자의 문에 대한 모든 정보를 조회", summary = "현재 로그인한 사용자 문 조회")
    public ApiEntity<DoorResponse> requestFindMyDoor(@Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(description = "현재 로그인한 사용자 문에 대한 모든 정보를 패치", summary = "현재 로그인한 사용자 문 패치")
    public ApiEntity<DoorResponse> requestPatchMyDoor(DoorRequest doorRequest, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
