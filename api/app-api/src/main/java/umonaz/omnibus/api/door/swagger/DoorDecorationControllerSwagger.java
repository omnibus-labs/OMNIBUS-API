package umonaz.omnibus.api.door.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.api.door.request.decoration.DoorDecorationPatchRequest;
import umonaz.omnibus.api.door.request.decoration.DoorDecorationRequest;
import umonaz.omnibus.api.door.response.decoration.ListDoorDecorationResponse;
import umonaz.omnibus.api.door.response.decoration.nested.DoorDecorationResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "door-decoration", description = "문 꾸미기 API")
public interface DoorDecorationControllerSwagger {

    @Operation(
            summary = "모든 문 꾸미기 도구 조회",
            description =
                    """
            모든 문 꾸미기 도구와 지우개 정책(eraserPolicy)을 조회합니다.

            eraserPolicy 는 「무료 N회」 안내용 메타이며 사용자와 무관한 공용 값입니다.
            남은 잔량은 GET /api/mydoor 의 eraserCount, 차감은 POST /api/mydoor/eraser/use 가 기준입니다.
            """)
    public ApiEntity<ListDoorDecorationResponse> requestFindAllDoorDecorations();

    @Operation(description = "문 꾸미기 도구를 조회합니다.", summary = "ID로 문 꾸미기 도구 조회")
    public ApiEntity<DoorDecorationResponse> requestFindDoorDecoration(@ValidUUID String id);

    @Operation(description = "문 꾸미기 도구를 생성합니다\n(type은 PAINT, SIGN, HANDLE 중 1)", summary = "문 꾸미기 도구 생성")
    public ApiEntity<DoorDecorationResponse> requestCreateDoorDecoration(DoorDecorationRequest decorationRequest);

    @Operation(description = "문 꾸미기 도구를 패치합니다.", summary = "문 꾸미기 도구 패치")
    public ApiEntity<DoorDecorationResponse> requestPatchDoorDecoration(
            @ValidUUID String id, DoorDecorationPatchRequest decorationReques);

    @Operation(description = "특정 문 꾸미기 도구를 삭제합니다.", summary = "ID로 문 꾸미기 도구 삭제")
    public ApiEntity<String> requestDeleteDoorDecoration(@ValidUUID String id);
}
