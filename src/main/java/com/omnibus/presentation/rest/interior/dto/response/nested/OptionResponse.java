package com.omnibus.presentation.rest.interior.dto.response.nested;

import com.omnibus.domain.interior.variant.Option;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class OptionResponse {

    private final String name;

    private final String imageUrl;

    private final Boolean isPaid;

    private final Integer price;

    public static OptionResponse of(final Option option){
        return OptionResponse.builder()
                             .name(option.getName())
                             .imageUrl(option.getImage().getFullUrl())
                             .isPaid(option.getIsPaid())
                             .price(option.getPrice())
                             .build();
    }
}
