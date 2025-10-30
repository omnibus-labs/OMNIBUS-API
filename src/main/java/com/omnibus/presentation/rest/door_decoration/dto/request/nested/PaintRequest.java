package com.omnibus.presentation.rest.door_decoration.dto.request.nested;

import java.util.Objects;

import lombok.Builder;

@Builder
public record PaintRequest(
    GradientRequest gradient,

    String handleColorName,

    Double aspectRatio
) {

    public PaintRequest{
        if(Objects.isNull(gradient)){
            gradient = GradientRequest.initialize();
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }
        if(Objects.isNull(handleColorName)){
            handleColorName = new String();
        }
    }
} 
