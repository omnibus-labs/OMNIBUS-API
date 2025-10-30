package com.omnibus.presentation.rest.interior.dto.request.nested;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.presentation.rest.interior.dto.request.common.GradientRequest;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record WallRequest(


    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double aspectRatio,

    @JsonProperty("gradient")
    GradientRequest gradientRequest,
    
    @JsonProperty("ui_properties")
    Map<String, Double> uiProperties
) {

    public WallRequest{
        if(Objects.isNull(uiProperties)){
            uiProperties = Collections.emptyMap();
        }
        if(Objects.isNull(gradientRequest)){
            gradientRequest = GradientRequest.initialize();
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }
    }


} 
