package com.omnibus.web.rest.door.dto.request.nested;

import com.omnibus.domain.door_decoration.nested.Position;

import lombok.Builder;

@Builder
public record PositionRequest(
    Double x,

    Double y
) {

    public static PositionRequest initialize(){
        return PositionRequest.builder()
                              .x(0.0)
                              .y(0.0)
                              .build();
    }

    public Position toEntity(){
        return Position.builder()
                       .x(x)
                       .y(y)
                       .build();
    }
} 
