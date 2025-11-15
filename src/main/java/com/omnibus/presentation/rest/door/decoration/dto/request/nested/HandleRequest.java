package com.omnibus.presentation.rest.door.decoration.dto.request.nested;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.core.annotation.VDUD;

import lombok.Builder;

@Builder
public record HandleRequest(
    @VDUD
    List<VariantRequest> handleVariants,

    PositionRequest position,

    Map<String, Double> size,

    @JsonProperty("ui_properties")
    Map<String, Double> uiProperties
) {
    public HandleRequest{
          if(Objects.isNull(handleVariants)){
              handleVariants = Collections.emptyList();
          }
          if(Objects.isNull(position)){
              position = PositionRequest.initialize();
          }
          if(Objects.isNull(size)){
              size = Collections.emptyMap();
          }
          if(Objects.isNull(uiProperties)){
              uiProperties = Collections.emptyMap();
          }
    }
}
