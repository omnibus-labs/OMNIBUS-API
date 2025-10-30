package com.omnibus.presentation.rest.interior.dto.request;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.interior.constant.FloorType;
import com.omnibus.presentation.rest.interior.dto.request.common.GradientRequest;
import com.omnibus.presentation.rest.interior.dto.request.common.PositionRequest;

import lombok.Builder;

@Builder
public record InteriorPatchRequest(
    String name,

    Boolean isPaid,

    String previewAssetsId,
    
    Integer price,
     /**
     * type에 따라 받는 값이 다름
     */

     //wall
     @JsonProperty("wallAspectRatio")
     Double wallAspectRatio,
     
     @JsonProperty("gradient")
     GradientRequest wallGradientRequest,

     @JsonProperty("wallUiProperties")
     Map<String, Double> wallUiProperties,
     
     //floor
     Double floorAspectRatio,

     FloorType floorType,

     Map<String, Object> floorPattern,

     //signs
     Double propWidth,

     Double propAspectRatio,

     PositionRequest propPositionRequest,
    
     Map<String, Double> propUiProperties,

     Integer layerOrder
) {
} 