package umonaz.omnibus.api.door.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import umonaz.omnibus.api.door.request.door.DoorRequest;
import umonaz.omnibus.api.door.request.door.EraserUseRequest;
import umonaz.omnibus.api.door.response.door.DoorResponse;
import umonaz.omnibus.api.door.response.door.EraserUseResponse;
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

    @Operation(
            summary = "지우개 1회 사용(차감)",
            description =
                    """
            문 꾸미기에서 지우개 모드에 들어가기 직전에 호출해 1회 사용을 확정한다.
            성공한 경우에만 지우개 모드에 진입하고, 응답의 eraserCount 로 화면을 갱신한다.
            GET /api/mydoor 의 eraserCount 와 같은 값이라 문을 다시 조회하지 않아도 된다.

            차감 대상은 언제나 로그인 사용자 본인의 문이다. 문 id 를 받지 않으므로 남의 문은 지목할 수 없다.

            요청 한 번이 차감 한 번이다. 멱등하지 않으므로 클라이언트는 지우개 모드 진입 시 한 번만 호출한다.
            취소·undo 로 되돌려주지 않는다.

            - `DOOR-004` 잔량 없음: 지우개 모드 진입 불가, 안내 후 GET /api/mydoor 로 잔량 재동기화
            - `DOOR-005` 지원하지 않는 source (현재 `free` 만 지원)
            """)
    public ApiEntity<EraserUseResponse> requestUseEraser(
            @Valid EraserUseRequest eraserUseRequest, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
