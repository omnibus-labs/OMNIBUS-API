package umonaz.omnibus.api.door.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;
import umonaz.omnibus.api.doodles.response.DoodleImageResponse;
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
                    + "currentHandle / currentPaint 는 채워져 내려갑니다. "
                    + "doodleImageUrl 은 문에 붙은 낙서 PNG 의 URL 이며, 낙서가 없으면 null 입니다. "
                    + "저장은 POST /api/mydoor/doodles 로 하며, PATCH /api/mydoor 의 body 에는 넣지 않습니다. "
                    + "예전의 doodles[] (스트로크 배열)는 더 이상 내려가지 않습니다. "
                    + "signs[] 의 catalogId 는 카탈로그 표지판 UUID(PATCH currentSign[].signId 에 그대로 넣는 값)이고, "
                    + "name 은 표시 이름입니다. 저장된 position · width · aspectRatio 등은 같은 객체에 펼쳐져 내려갑니다. "
                    + "postits[] 는 문 표면에 붙어 있는 포스트잇(active)만 담습니다 — 보관함으로 옮긴 포스트잇은 빠집니다. "
                    + "GET /api/postIt/by-user/{doorId} 의 active 와 같은 집합·같은 좌표라, 문을 확대하기 전후로 마커가 달라지지 않습니다. "
                    + "보관함 목록은 이 응답에 없습니다. 그쪽 API 의 archived 로 조회하며, 문 UI 에는 그리지 않습니다.",
            summary = "현재 로그인한 사용자 문 조회")
    public ApiEntity<DoorResponse> requestFindMyDoor(@Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "현재 로그인한 사용자 문에 대한 모든 정보를 패치합니다. "
                    + "currentSign[].signId 에는 카탈로그 표지판 UUID 를 넣습니다 — GET 응답 signs[].catalogId 값을 그대로 쓰면 됩니다. "
                    + "signs[].name(표시 이름)을 넣으면 400(올바른 UUID 형식이 아닙니다)입니다. "
                    + "settings 에는 position · width · aspectRatio · placedSignId 등 배치값만 담습니다. "
                    + "currentSign 을 보내지 않으면 붙은 표지판을 그대로 두고, 빈 배열이면 모두 뗍니다. "
                    + "응답은 GET 과 같은 모양이며, postits[] 도 같은 규칙으로 active 만 담습니다.",
            summary = "현재 로그인한 사용자 문 패치")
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

            `source=rewarded` 는 무료를 다 쓴 뒤의 재원이다. 오픈 베타 동안 인앱 결제 자리를 보상형 광고 시청이 대신한다.
            광고를 띄울 때 SSV 옵션에 `userId`(로그인 UUID)와 `customData={"purchaseType":"PAID_ERASER"}` 를 넣어야 한다.
            대상이 언제나 본인의 MY DOOR 라 `targetUserId` 는 넣지 않는다.
            **무료 잔량(eraserCount)을 건드리지 않으므로 응답의 값은 그대로다** — 그 칸은 언제나 남은 무료이고,
            앱은 0 이면 다음 지우개부터 광고를 띄운다.

            - `DOOR-004` 잔량 없음(`free`): 지우개 모드 진입 불가, 안내 후 GET /api/mydoor 로 잔량 재동기화
            - `DOOR-005` 지원하지 않는 source (`free`, `rewarded` 만 지원)
            - `AD-006` (`rewarded`) 쓸 수 있는 보상형 광고 시청 기록이 없음. 콜백 지연이면 1초 간격으로 몇 번 재시도한다
            - `AD-008` (`rewarded`) 다른 기능을 위한 리워드
            - `AD-009` (`rewarded`) 이미 쓴 리워드
            """)
    public ApiEntity<EraserUseResponse> requestUseEraser(
            @Valid EraserUseRequest eraserUseRequest, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            summary = "내 문 낙서 저장(지우개 반영)",
            description =
                    """
            MY DOOR 꾸미기에서 고친 낙서를 저장한다. 지우개로 지운 결과도 이 요청으로 확정된다.

            올리는 것은 이번에 지운 자리가 아니라 **합성이 끝난 PNG 한 장**이다.
            클라이언트가 기존 낙서 PNG 를 배경으로 깔고 BlendMode.clear 로 픽셀을 지운 결과를 export 해 보낸다.
            지우개가 지나간 자리의 낙서는 누가 그렸든 겹쳐 있든 함께 사라진다.

            대상은 언제나 로그인 사용자 본인의 문이다. 문 id 를 받지 않으므로 남의 문은 지목할 수 없다.
            문이 아직 없으면 이 요청이 만들어 준다(GET /api/mydoor 와 같은 규칙).

            페인트·손잡이·표찰은 PATCH /api/mydoor 로 따로 저장한다.
            낙서 URL 은 그 요청의 body 에 넣지 않는다. 이 API 만 doodleImageUrl 을 바꾼다.

            이미지 규격과 오류는 POST /api/doodles/{doorId} 와 같다.
            PNG(RGBA) · 가로 : 세로 = 3 : 5(권장 500 x 833) · 512KB 이하이며, 비율이 어긋나면
            같은 낙서가 피드와 MY DOOR 에서 다른 모양으로 보인다.

            - `DOODLE-003` PNG 가 아니거나 512KB 를 넘음
            """)
    public ApiEntity<DoodleImageResponse> requestSaveMyDoodleImage(
            @Parameter(description = "합성이 끝난 낙서 PNG") MultipartFile doodleImage,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            summary = "내 문 낙서 전체 삭제",
            description =
                    """
            내 문의 낙서를 통째로 지운다. 스토리지의 파일은 회수되고 doodleImageUrl 은 null 이 된다.

            대상 판정은 저장과 같다 — 언제나 로그인 사용자 본인의 문이다.

            낙서가 없는 문에 불러도 성공으로 돌려준다. 목적이 「지워진 상태로 만든다」라 두 번 눌러도
            결과가 같고, 앱이 삭제 버튼을 언제 열어 둘지 따로 계산하지 않아도 된다.

            응답은 저장과 같은 모양이며 doodleImageUrl 이 null 이다. 지운 뒤의 상태를 그대로 내려주므로
            앱은 저장과 삭제를 같은 방식으로 화면에 반영한다.
            """)
    public ApiEntity<DoodleImageResponse> requestDeleteMyDoodleImage(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
