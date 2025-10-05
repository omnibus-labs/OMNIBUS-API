package com.omnibus.web.rest.door_decoration.dto.request.nested;

import java.util.Objects;

import lombok.Builder;

@Builder
public record SignRequet(
    String signAssetsId,

    Double width,

    Double top,

    Double left,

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
        if(Objects.isNull(top)){
            top = 0.0;
        }
        if(Objects.isNull(left)){
            left = 0.0;
        }
    }
}

