package com.omnibus.presentation.rest.interior.dto.request.nested;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.infrastructure.common.CrudGroup.Create;
import com.omnibus.infrastructure.common.CrudGroup.Update;
import com.omnibus.presentation.rest.interior.dto.request.common.PositionRequest;
import com.omnibus.presentation.rest.interior.dto.request.common.VariantRequest;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record PropRequest(
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double width,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double aspectRatio,

    @JsonProperty("position")
    PositionRequest positionRequest,

    @JsonProperty("ui_properties")
    Map<String, Object> uiProperties,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Integer layerOrder,

    @JsonProperty("variant")
    VariantRequest variantRequest
) {

    public PropRequest{
        if(Objects.isNull(uiProperties)){
            uiProperties = Collections.emptyMap();
        }
        if(Objects.isNull(positionRequest)){
            positionRequest = PositionRequest.initialize();
        }
        if(Objects.isNull(width)){
            width = 0.0;
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }
        if(Objects.isNull(layerOrder)){
            layerOrder = 0;
        }
    }

} 
