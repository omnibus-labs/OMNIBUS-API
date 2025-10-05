package com.omnibus.application.items;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.core.PatchProvider;
import com.omnibus.domain.items.RoomItem;
import com.omnibus.infra.repository.RoomItemRepository;
import com.omnibus.web.rest.items.dto.RoomItemRequest;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class RoomItemService {

    private final RoomItemRepository roomItemsRepository;

    //READ operations
    public List<RoomItem> findRoomItems(){
        return roomItemsRepository.findAll();
    }

    public RoomItem findRoomItem(final String id){
        return roomItemsRepository.findById(UUID.fromString(id))
            .orElseThrow(() -> new UnsupportedOperationException("아직 구현중입니다!"));
    }

    public RoomItem createRoomItem(final RoomItem roomItem){
        if(Objects.isNull(roomItem.getInteriorItem())){
            throw new UnsupportedOperationException("구현중입니다.");
        }
        return roomItemsRepository.save(roomItem);
    }

    public RoomItem updateRoomItem(final RoomItemRequest roomItemRequest){
        return findRoomItem(roomItemRequest.id()).update(roomItemRequest);
    }

    public RoomItem patchRoomItem(final String id,final RoomItemRequest roomItemRequest){
        return PatchProvider.execute(findRoomItem(id), roomItemRequest);
    }

    public void deleteInteriorItem(String id){
        try{
            roomItemsRepository.deleteById(UUID.fromString(id));  
        }
        catch(Exception exception){
            exception.getStackTrace();
        }
    }

    public void deleteInteriorItems(){
        roomItemsRepository.deleteAll();
    }
}
