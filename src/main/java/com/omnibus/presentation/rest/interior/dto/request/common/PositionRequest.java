package com.omnibus.presentation.rest.interior.dto.request.common;

import com.omnibus.domain.interior.vo.Position;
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
