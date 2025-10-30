package com.omnibus.presentation.rest.postits.dto.nested.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import com.omnibus.domain.postits.vo.Position;

@Builder
public record PositionRequest(


    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double dx,

    
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double dy
) {

    public Position toEntity(){
        return Position.builder()
                       .dx(dx)
                       .dy(dy)
                       .build();
    }
} 
