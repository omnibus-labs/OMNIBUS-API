package com.omnibus.utils.items;

import static com.omnibus.utils.items.RandomUtil.*;

import com.omnibus.domain.items.RoomItem;

import lombok.Getter;

public class RoomItemUtil {

    @Getter
    static enum Number{
        POSITION_X(50,"RoomItem(positionX) 난수 설정"),
        POSITION_Y(50,"RoomItem(positionY) 난수 설정"),
        SCALE(50,"RoomItem(scale) 난수 설정"),
        Z_INDEX(50, "RoomItem(zIndex) 난수 설정");

        private final Integer number;
        private final String description;
        
        Number(final Integer number, final String description){
            this.description = description;
            this.number = number;
        }
    }

    public static RoomItem createDummyRoomItem(){
        return RoomItem.builder()
            .positionX(createRandomSecureDouble(Number.POSITION_X.getNumber()))
            .positionY(createRandomSecureDouble(Number.POSITION_Y.getNumber()))
            .scale(createRandomSecureDouble(Number.SCALE.getNumber()))
            .zIndex(createRandomSecureInteger(Number.Z_INDEX.getNumber()))
            .build();
    }
}
