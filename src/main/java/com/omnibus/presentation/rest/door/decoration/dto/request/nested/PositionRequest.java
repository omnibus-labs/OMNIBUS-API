package com.omnibus.presentation.rest.door.decoration.dto.request.nested;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door.decoration.vo.Position;

import lombok.Builder;

@Builder
public record PositionRequest(
    @JsonProperty("x")
    Double dx,

    @JsonProperty("y")
    Double dy
) {

    public static PositionRequest initialize(){
        return PositionRequest.builder()
                              .dx(0.0)
                              .dy(0.0)
                              .build();
    }

    public Position toEntity(){
        return Position.builder()
                       .dx(dx)
                       .dy(dy)
                       .build();
    }
} 
