package com.omnibus.presentation.rest.door.decoration.dto.request.nested;

import java.util.Objects;

import lombok.Builder;

@Builder
public record SignRequet(
    String signAssetsId,

    Double width,

    PositionRequest position,

    Double aspectRatio
) {
    public SignRequet{
        if(Objects.isNull(signAssetsId)){
            signAssetsId = new String();
        }
        if(Objects.isNull(width)){
            width = 0.0;
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }
        if(Objects.isNull(position)){
            position = PositionRequest.initialize();
        }
    }
}

