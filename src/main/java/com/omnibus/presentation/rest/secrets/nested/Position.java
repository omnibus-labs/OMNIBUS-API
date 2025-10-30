package com.omnibus.presentation.rest.secrets.nested;

import lombok.Builder;

@Builder
public record Position(

    Double dx,

    Double dy
) {

    public com.omnibus.domain.secrets.vo.Position toEntity(){
        return com.omnibus.domain.secrets.vo.Position.builder()
                                                 .dx(dx)
                                                 .dy(dy)
                                                 .build();
    }

    public static Position of(com.omnibus.domain.secrets.vo.Position position){
        return Position.builder()
                       .dx(position.getDx())
                       .dy(position.getDy())
                       .build();
    }
} 