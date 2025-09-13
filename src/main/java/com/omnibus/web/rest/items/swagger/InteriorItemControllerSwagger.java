package com.omnibus.web.rest.items.swagger;

import java.util.List;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.items.dto.InteriorItemRequest;
import com.omnibus.web.rest.items.dto.InteriorItemResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "InteriorItem", description = "InteriorItem 관련 로직을 처리합니다.")
public interface InteriorItemControllerSwagger {

    @Operation(description = "모든 엔티티를 조회합니다.", summary = "모든 엔티티 조회")
    public ApiEntity<List<InteriorItemResponse>> requestFindInteriorItem();

    @Operation(description = "엔티티를 조회합니다.", summary = "ID로 조회")
    public ApiEntity<InteriorItemResponse> requestFindInteriorItem(String id);

    @Operation(description = "더미데이터를 만듭니다(DB 저장됨).", summary = "더미데이터 생성")
    public ApiEntity<InteriorItemResponse> requestCreateDummyInteriorItem();

    @Operation(description = "엔티티를 수정합니다.", summary = "엔티티 수정")
    public ApiEntity<InteriorItemResponse> requestUpdateInteriorItem(InteriorItemRequest interiorItemRequest);

    @Operation(description = "엔티티를 패치합니다.", summary = "엔티티 패치")
    public ApiEntity<InteriorItemResponse> requestPatchInteriorItem(String id , InteriorItemRequest interiorItemRequest);

    @Operation(description = "엔티티를 삭제합니다.", summary = "ID로 삭제")
    public ApiEntity<String> requestDelteInteriorItem( String id);

    @Operation(description = "엔티티를 전체 삭제합니다.", summary = "(테스트 경우에만 사용)")
    public ApiEntity<String> requestDelteAllInteriorItem();

}
