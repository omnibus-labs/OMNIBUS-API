package com.omnibus.dto.items;

import java.util.UUID;

import com.omnibus.domain.items.RoomItem;
import com.omnibus.dto.nested.InteriorItem;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class RoomItemResponse {
    private final String id;

    private final Double positionX;

    private final Double positionY;

    private final Double scale;

    private final Integer zIndex;

    private final InteriorItem interiorItem;

    public static RoomItemResponse of(RoomItem roomItem){
        return RoomItemResponse.builder()
                .id(roomItem.getId().toString())
                .positionX(roomItem.getPositionX())
                .positionY(roomItem.getPositionY())
                .scale(roomItem.getScale())
                .zIndex(roomItem.getZIndex())
                .interiorItem(InteriorItem.of(roomItem.getInteriorItem()))
                .build();
    }
}
