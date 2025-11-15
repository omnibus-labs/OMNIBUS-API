package com.omnibus.presentation.rest.interior.dto.response.nested;

import java.util.List;

import com.omnibus.domain.interior.variant.InteriorVariant;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class VariantResponse {

    private final String type;

    private final String defaultOptionName;

    private final List<OptionResponse> options;

    public static VariantResponse of(final InteriorVariant variant){
        return VariantResponse.builder()
                              .type(variant.getType())
                              .defaultOptionName(variant.getDefaultOptionName())
                              .options(
                                variant.getOptions()
                                       .stream()
                                       .map(OptionResponse::of)
                                       .toList()
                              )
                              .build();
    }
}
