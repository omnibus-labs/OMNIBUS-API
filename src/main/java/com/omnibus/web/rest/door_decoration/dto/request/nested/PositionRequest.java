package com.omnibus.web.rest.door_decoration.dto.request.nested;

import com.omnibus.domain.door_decoration.vo.Position;

import lombok.Builder;

@Builder
public record PositionRequest(
    Double dx,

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
