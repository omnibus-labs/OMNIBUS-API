package umonaz.omnibus.api.interior.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.api.interior.request.InteriorPatchRequest;
import umonaz.omnibus.api.interior.request.InteriorRequest;
import umonaz.omnibus.api.interior.request.OptionRequest;
import umonaz.omnibus.api.interior.response.InteriorResponse;
import umonaz.omnibus.api.interior.response.ListInteriorResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "interior", description = "방 꾸미기 API")
public interface InteriorControllerSwagger {

    @Operation(
            description = "모든 방 꾸미기 도구를 조회합니다."
                    + " walls · floors · props 세 배열 모두 기획이 정한 노출 순서로 내려갑니다(display_order)."
                    + " props[].variant.options 의 배열 위치가 곧 앱의 colorIndex 이고, 첫 자리(0)의 색이 그 소품의"
                    + " 기본색이자 소품 탭 썸네일(props[].imageUrl)의 색입니다."
                    + " V2026.09.14 부로 책상 · 책선반의 첫 색이 갈색, 시계의 첫 색이 민트로 바뀌었습니다."
                    + " 세 소품은 0 번과 1 번 자리가 맞바뀌었고, 이미 꾸며 둔 방이 저장해 둔 colorIndex 는 서버가"
                    + " 함께 옮겨 두어 사용자가 고른 색은 그대로입니다.",
            summary = "모든 방 꾸미기 도구 조회")
    public ApiEntity<ListInteriorResponse> requestFindAllInteriors();

    @Operation(description = "방 꾸미기 도구를 생성합니다 (type은 wall, floor, prop 1)", summary = "방 꾸미기 도구 생성")
    public ApiEntity<InteriorResponse> requestCreateInterior(InteriorRequest interiorRequest);

    @Operation(description = "PROP 타입인 방 꾸미기 도구 옵션을 생성합니다", summary = "옵션 생성")
    public ApiEntity<InteriorResponse> requestCreateOptionForInterior(
            @ValidUUID String id, OptionRequest optionRequest);

    @Operation(description = "방 꾸미기 도구를 패치합니다.", summary = "방 꾸미기 도구 패치")
    public ApiEntity<InteriorResponse> requestPatchInterior(
            @ValidUUID String id, InteriorPatchRequest interiorPatchRequest);
}
