package com.omnibus.dto.secrets.nested;

import lombok.Builder;

@Builder
public record Position(

    Double dx,

    Double dy
) {

    public com.omnibus.domain.nested.Position toEntity(){
        return com.omnibus.domain.nested.Position.builder()
                                                 .dx(dx)
                                                 .dy(dy)
                                                 .build();
    }

    public static Position of(com.omnibus.domain.nested.Position position){
        return Position.builder()
                       .dx(position.getDx())
                       .dy(position.getDy())
                       .build();
    }
} 