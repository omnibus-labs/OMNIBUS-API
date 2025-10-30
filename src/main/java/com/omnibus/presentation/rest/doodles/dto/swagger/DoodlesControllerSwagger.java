package com.omnibus.presentation.rest.doodles.dto.swagger;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.doodles.dto.DoodlesRequest;
import com.omnibus.presentation.rest.doodles.dto.DoodlesResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "doodle", description = "낙서 API")
public interface DoodlesControllerSwagger  {

    @Operation(description = "피드(Feed)에서 보이는 다른 사용자의 문에 낙서를 생성한 뒤 해당 문의 전체 최신 낙서 데이터로 덮어씀.", summary = "피드(Feed)에 다른 사용자의 문에 낙서를 생성")
    public ApiEntity<DoodlesResponse> requestCreateDoodles(@VDUD String id , DoodlesRequest doodlesRequest);
} 
