package com.omnibus.presentation.rest.interior.dto.request.common;

import com.omnibus.domain.interior.variant.InteriorVariant;

import lombok.Builder;

@Builder
public record VariantRequest(

    String type,

    String defaultOptionName
) {
    

    public InteriorVariant toEntity(){
        return InteriorVariant.builder()
                      .type(type)
                      .defaultOptionName(defaultOptionName)
                      .build();
    }
} 
