package com.omnibus.presentation.rest.door.decoration.dto.request;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.core.annotation.VDUD;
import com.omnibus.presentation.rest.door.decoration.dto.request.nested.GradientRequest;
import com.omnibus.presentation.rest.door.decoration.dto.request.nested.PositionRequest;
import com.omnibus.presentation.rest.door.decoration.dto.request.nested.VariantRequest;

import lombok.Builder;

@Builder
public record DoorDecorationPatchRequest(
    String name,

    Boolean isPaid,

    @VDUD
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
     @VDUD
     List<VariantRequest> handleVariants,

     PositionRequest handlePosition,

     Map<String, Double> size,

     @JsonProperty("ui_properties")
     Map<String, String> uiProperties,

     //signs
     @VDUD
     String signAssetsId,

     Double signWidth,

     PositionRequest signPosition,

     Double signAspectRatio
) {

    @JsonIgnore
    public boolean isAssetPresent(){
        return Objects.nonNull(previewAssetsId);
    }

    @JsonIgnore
    public boolean isVariantPresent(){
        return Objects.nonNull(handleVariants) && !handleVariants.isEmpty();
    }

    @JsonIgnore
    public boolean isSignAssetPresent(){
        return Objects.nonNull(signAssetsId);
    }
} 
