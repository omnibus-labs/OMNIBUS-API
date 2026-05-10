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

    @Operation(description = "모든 방 꾸미기 도구를 조회합니다.", summary = "모든 방 꾸미기 도구 조회")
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
