package com.omnibus.presentation.rest.interior.dto.request.nested;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.interior.constant.FloorType;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record FloorRequest(

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double aspectRatio,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    @JsonProperty("type")
    FloorType floorType,

    Map<String, Object> pattern 
) {

    public FloorRequest{
        if(Objects.isNull(pattern)){
            pattern = Collections.emptyMap();
        }
        if(Objects.isNull(floorType)){
            floorType = FloorType.NONE;
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }

    }
}
