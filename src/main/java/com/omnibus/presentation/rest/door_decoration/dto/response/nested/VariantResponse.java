package com.omnibus.presentation.rest.door_decoration.dto.response.nested;

import com.omnibus.domain.door_decoration.variant.HandleVariant;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class VariantResponse {

    private final String slot;

    private final String imageUrl;

    public static VariantResponse of(final HandleVariant variant){
        return VariantResponse.builder()
                              .slot(variant.getSlot())
                              .imageUrl(variant.getImage().getFullUrl())
                              .build();
    }
}
