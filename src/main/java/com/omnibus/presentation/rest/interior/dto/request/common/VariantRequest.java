package com.omnibus.presentation.rest.interior.dto.request.common;

import com.omnibus.domain.interior.variant.Variant;

import lombok.Builder;

@Builder
public record VariantRequest(

    String type,

    String defaultOptionName
) {
    

    public Variant toEntity(){
        return Variant.builder()
                      .type(type)
                      .defaultOptionName(defaultOptionName)
                      .build();
    }
} 
