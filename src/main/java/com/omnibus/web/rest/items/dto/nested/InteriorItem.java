package com.omnibus.web.rest.items.dto.nested;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class InteriorItem {
    private final String id;
    private final String category;
    private final String name;
    private final String imageUrl;
    private final Double width;
    private final Double height;
    private final Integer price;

    public static InteriorItem of(com.omnibus.domain.items.InteriorItem interiorItem){
        return InteriorItem.builder()
            .id(interiorItem.getId().toString())
            .category(interiorItem.getCategory())
            .name(interiorItem.getName())
            .imageUrl(interiorItem.getImageUrl())
            .width(interiorItem.getWidth())
            .height(interiorItem.getHeight())
            .price(interiorItem.getPrice())
            .build();
    }
}