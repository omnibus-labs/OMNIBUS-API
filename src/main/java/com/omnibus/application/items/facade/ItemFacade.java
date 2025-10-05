package com.omnibus.application.items.facade;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.items.InteriorItemService;
import com.omnibus.application.items.RoomItemService;
import com.omnibus.core.items.RoomItemProvider;
import com.omnibus.domain.items.InteriorItem;
import com.omnibus.domain.items.RoomItem;
import com.omnibus.web.rest.items.dto.RoomItemRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional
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

        RoomItem roomItem = RoomItemProvider.createDummyRoomItem();
        roomItem.settingRelationShip(interiorItem);

        return roomItemService.createRoomItem(roomItem);
    }
}
