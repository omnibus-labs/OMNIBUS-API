package com.omnibus.presentation.rest.interior.swagger;


import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.interior.dto.request.InteriorPatchRequest;
import com.omnibus.presentation.rest.interior.dto.request.InteriorRequest;
import com.omnibus.presentation.rest.interior.dto.request.OptionRequest;
import com.omnibus.presentation.rest.interior.dto.response.InteriorResponse;
import com.omnibus.presentation.rest.interior.dto.response.ListInteriorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "interior", description = "방 꾸미기 API")
public interface InteriorControllerSwagger {

    @Operation(description = "모든 방 꾸미기 도구를 조회합니다.", summary = "모든 방 꾸미기 도구 조회")
    public ApiEntity<ListInteriorResponse> requestFindAllInteriors();

    @Operation(description = "방 꾸미기 도구를 생성합니다 (type은 wall, floor, prop 1)", summary = "방 꾸미기 도구 생성")
    public ApiEntity<InteriorResponse> requestCreateInterior(InteriorRequest interiorRequest);

    @Operation(description = "PROP 타입인 방 꾸미기 도구 옵션을 생성합니다", summary = "옵션 생성")
    public ApiEntity<InteriorResponse> requestCreateOptionForInterior(@VDUD String id,  OptionRequest optionRequest);

    @Operation(description = "방 꾸미기 도구를 패치합니다.", summary = "방 꾸미기 도구 패치")
    public ApiEntity<InteriorResponse> requestPatchInterior( @VDUD String id, InteriorPatchRequest interiorPatchRequest);
} 
