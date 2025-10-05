package com.omnibus.web.rest.door_decoration.dto.request;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.web.rest.door_decoration.dto.request.nested.GradientRequest;

import lombok.Builder;

@Builder
public record DoorDecorationPatchRequest(
    String name,

    Boolean isPaid,

    String previewAssetsId,
    
    Integer price,
     /**
     * type에 따라 받는 값이 다름
     */

     //paint
     GradientRequest gradient,
     
     String handleColorName,

     Double paintAspectRatio,
     
     //handle
     Map<String, String> variants,

     Map<String, Double> position,

     Map<String, Double> size,

     @JsonProperty("ui_properties")
     Map<String, String> uiProperties,

     //signs
     String signAssetsId,

     Double signWidth,

     Double signTop,

     Double signLeft,

     Double signAspectRatio
) {} 
