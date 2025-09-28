package com.omnibus.application.door.facade;

import java.util.Collections;
import java.util.List;
import java.util.Objects;


import org.springframework.stereotype.Component;

import com.omnibus.application.door.CurrentDoorDecoratioService;
import com.omnibus.application.door.DoorService;
import com.omnibus.application.door_decoration.DoorDecorationService;
import com.omnibus.application.users.UserService;
import com.omnibus.domain.door.CurrentDoorDecoration;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.domain.users.Users;
import com.omnibus.web.rest.door.dto.RetrievedCurrentSign;
import com.omnibus.web.rest.door.dto.request.DoorRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DoorFacade {

    private final DoorDecorationService doorDecorationService;

    private final DoorService doorService;

    private final CurrentDoorDecoratioService currentDoorDecoratioService;

    private final UserService userService;

    //유저 정보를 찾아서 개인 문을 조회
    //문이 존재하지 않으면 새로 생성 
    public Door findMyDoorOrDefault(final String userId){
        //유저 검증
        Users user = userService.findUser(userId);
        
        if(!doorService.existsDoorForUser(userId)){
            return createDoor(DoorRequest.toDefault(userId), user);
        }
        else{
            return findDoorForUser(userId);
        }
    }

    //유저 정보를 찾아서 개인 문을 패치
    //문이 존재하지 않으면 새로 생성 
    public Door patchMyDoor(DoorRequest doorRequest,String userId){
        //문 조회
        Door door = doorService.findDoorForUser(userId);
        
        return patchDoor(door,doorRequest);
    }

    public Door findDoor(final String doorId){
        return doorService.findDoor(doorId);
    }

    public List<RetrievedCurrentSign> retrievedCurrentSigns(Door door){
            if(Objects.nonNull(door.getCurrentDoorDecoration()) && Objects.nonNull(door.getCurrentDoorDecoration().getSign()) && !door.getCurrentDoorDecoration().getSign().keySet().isEmpty()){
                return door.getCurrentDoorDecoration().getSign().entrySet().stream()
                                                  .map( entry -> 
                                                    RetrievedCurrentSign.builder()
                                                                        .sign(doorDecorationService.findDoorDecoration(entry.getKey().toString(), Sign.class))
                                                                        .currentSignSettings(entry.getValue())
                                                                        .build()).toList();     
            }
            else{
                return Collections.emptyList();
            }                          
    }

    public Door findDoorForUser(final String userId){
        return doorService.findDoorForUser(userId);
    }

    public List<Door> findDoors(){
        return doorService.findDoors(); 
    }

    public Door createDoor(DoorRequest doorRequest, Users user){
        Door door = Door.builder()
                        .user(user)
                        .build();

        user.setRelationShip(door);
        userService.updateUser(user);
        return patchDoor(door, doorRequest);
    }

    private Door patchDoor(Door door,DoorRequest doorRequest){
        CurrentDoorDecoration currentDoorDecoration = door.getCurrentDoorDecoration();

        if(doorRequest.existsCurrentHandle()){
            Handle handle = doorDecorationService.findDoorDecoration(doorRequest.currentHandleRequest().handleId(), Handle.class);
            
            if(Objects.isNull(currentDoorDecoration)){
                currentDoorDecoration = CurrentDoorDecoration.builder()
                                                             .handle(handle)
                                                             .currentHandleSettings(doorRequest.currentHandleRequest().toEntity())
                                                             .door(door)
                                                             .build();
                currentDoorDecoratioService.save(currentDoorDecoration);
            }
            else{
                currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                             .handle(handle)
                                                             .currentHandleSettings(doorRequest.currentHandleRequest().toEntity())
                                                             .build();
            }

            door.setRelationShip(currentDoorDecoration);
        }

        if(doorRequest.existsCurrentPaint()){
            Paint paint = doorDecorationService.findDoorDecoration(doorRequest.currentPaintRequest().paintId(), Paint.class);
            
            if(Objects.isNull(currentDoorDecoration)){
                currentDoorDecoration = CurrentDoorDecoration.builder()
                                                             .paint(paint)
                                                             .currentPaintSettings(doorRequest.currentPaintRequest().toEntity())
                                                             .door(door)
                                                             .build();
                currentDoorDecoratioService.save(currentDoorDecoration);
            }
            else{
                currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                             .paint(paint)
                                                             .currentPaintSettings(doorRequest.currentPaintRequest().toEntity())
                                                             .build();
            }

            door.setRelationShip(currentDoorDecoration);
        }

        if(doorRequest.existsCurrentSignRequest()){
            if(Objects.isNull(currentDoorDecoration)){
                currentDoorDecoration = CurrentDoorDecoration.builder()
                                                             .sign(doorRequest.toCurrentSign())
                                                             .door(door)
                                                             .build();

                currentDoorDecoratioService.save(currentDoorDecoration);
            }
            else{
                currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                             .sign(doorRequest.toCurrentSign())
                                                             .build();
            }

            door.setRelationShip(currentDoorDecoration);              
        }
        
        return doorService.updateDoor(door);
    }
}
