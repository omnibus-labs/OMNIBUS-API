package com.omnibus.web.rest.items.dto.nested;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public class RoomItem {
    private final String id;

    private final Double positionX;

    private final Double positionY;

    private final Double scale;

    private final Integer zIndex;

    public static RoomItem of(com.omnibus.domain.items.RoomItem roomItem){
        return RoomItem.builder()
                .id(roomItem.getId().toString())
                .positionX(roomItem.getPositionX())
                .positionY(roomItem.getPositionY())
                .scale(roomItem.getScale())
                .zIndex(roomItem.getZIndex())
                .build();
    }
}
