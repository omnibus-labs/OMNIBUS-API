package com.omnibus.application.door.facade;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.omnibus.application.door.DoorService;
import com.omnibus.application.door_decoration.DoorDecorationService;
import com.omnibus.application.users.UserService;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.web.rest.door.dto.request.DoorRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DoorFacade {

    private final DoorDecorationService doorDecorationService;

    private final DoorService doorService;

    private final UserService userService;

    public Door findDoor(final String doorId){
        return doorService.findDoor(doorId);
    }

    public Door findDoorForUser(final String userId){
        return doorService.findDoorByUserId(userId);
    }

    public List<Door> findDoors(){
        return doorService.findDoors(); 
    }

    public Door createDoor(DoorRequest doorRequest){
        Door door = doorRequest.toEntity();

        if(Objects.nonNull(doorRequest.currentHandleRequest().handleId())){    
            door = door.toBuilder()
                       .currentHandle(
                         door.getCurrentHandle()
                             .toBuilder()
                             .handle((Handle)doorDecorationService.findDoorDecoration(doorRequest.currentHandleRequest().handleId()))
                             .build()
                       )
                       .build();
        }

        if(Objects.nonNull(doorRequest.currentPaintRequest().paintId())){
            door = door.toBuilder()
                       .currentPaint(
                        door.getCurrentPaint()
                            .toBuilder()
                            .paint((Paint)doorDecorationService.findDoorDecoration(doorRequest.currentHandleRequest().handleId()))
                            .build()
                       )
                       .build();
        }

        if(Objects.nonNull(doorRequest.currentSignRequest().signIds()) && !doorRequest.currentSignRequest().signIds().isEmpty()){
            door = door.toBuilder()
                       .currentSign(
                        door.getCurrentSign()
                            .toBuilder()
                            .signs(
                                doorDecorationService.findDoorDecorations(doorRequest.currentSignRequest().signIds())
                                                     .stream()
                                                     .map(doorDecoration -> (Sign) doorDecoration)
                                                     .toList()
                            )
                            .build()
                        )
                        .build();
        }
        
        return doorService.createDoor(
            door.toBuilder()
                   .user(userService.setRelationShip(userService.findUser(doorRequest.userId()), door))
                   .build()
        );
    }
}
