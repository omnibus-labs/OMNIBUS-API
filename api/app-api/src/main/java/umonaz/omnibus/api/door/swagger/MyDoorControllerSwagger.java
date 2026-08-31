package umonaz.omnibus.api.door.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.door.request.door.DoorRequest;
import umonaz.omnibus.api.door.response.door.DoorResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@Tag(name = "myDoor", description = "내 문 API")
public interface MyDoorControllerSwagger {

    @Operation(
            description = "현재 로그인한 사용자의 문에 대한 모든 정보를 조회합니다. 문이 아직 없으면 이 요청이 만들어 줍니다. "
                    + "새로 만든 문에는 기본 손잡이·페인트가 저장되므로, 꾸미기를 한 번도 저장하지 않았어도 "
                    + "currentHandle / currentPaint 는 채워져 내려갑니다.",
            summary = "현재 로그인한 사용자 문 조회")
    public ApiEntity<DoorResponse> requestFindMyDoor(@Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(description = "현재 로그인한 사용자 문에 대한 모든 정보를 패치", summary = "현재 로그인한 사용자 문 패치")
    public ApiEntity<DoorResponse> requestPatchMyDoor(
            DoorRequest doorRequest, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
