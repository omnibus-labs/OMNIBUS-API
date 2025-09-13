package com.omnibus.web.rest.items.dto;

import java.util.List;
import java.util.stream.Collectors;

import com.omnibus.domain.items.InteriorItem;
import com.omnibus.web.rest.items.dto.nested.RoomItem;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class InteriorItemResponse {
    private final String id;
    private final String category;
    private final String name;
    private final String imageUrl;
    private final Double width;
    private final Double height;
    private final Integer price;
    private final List<RoomItem> roomItems;

    public static InteriorItemResponse of(InteriorItem interiorItem){
        return InteriorItemResponse.builder()
            .id(interiorItem.getId().toString())
            .category(interiorItem.getCategory())
            .name(interiorItem.getName())
            .imageUrl(interiorItem.getImageUrl())
            .width(interiorItem.getWidth())
            .height(interiorItem.getHeight())
            .price(interiorItem.getPrice())
            .roomItems(
                interiorItem.getRoomItems()
                            .stream()
                            .map(RoomItem::of)
                            .collect(Collectors.toList())
            )
            .build();
    }
}
