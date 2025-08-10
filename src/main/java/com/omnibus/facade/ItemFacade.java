package com.omnibus.facade;

import org.springframework.stereotype.Component;

import com.omnibus.domain.items.InteriorItem;
import com.omnibus.domain.items.RoomItem;
import com.omnibus.dto.items.RoomItemRequest;
import com.omnibus.service.items.InteriorItemService;
import com.omnibus.service.items.RoomItemService;
import com.omnibus.utils.items.RoomItemUtil;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ItemFacade {
    private final InteriorItemService interiorItemService;
    private final RoomItemService roomItemService;

    public RoomItem createRoomItem(final RoomItemRequest roomItemRequest){
        InteriorItem interiorItem = interiorItemService.findInteriorItem(roomItemRequest.id());
        
        RoomItem roomItem = roomItemRequest.toEntity();
        roomItem.settingRelationShip(interiorItem);

        return roomItemService.createRoomItem(roomItem);
    }

    public RoomItem createDummyRoomItem(final String id){
        InteriorItem interiorItem = interiorItemService.findInteriorItem(id);

        RoomItem roomItem = RoomItemUtil.createDummyRoomItem();
        roomItem.settingRelationShip(interiorItem);

        return roomItemService.createRoomItem(roomItem);
    }
}
