package com.omnibus.application.door.facade;

import java.util.Collections;
import java.util.List;
import java.util.Objects;


import org.springframework.stereotype.Component;

import com.omnibus.application.door.DoorService;
import com.omnibus.application.door_decoration.DoorDecorationService;
import com.omnibus.application.users.UserService;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentHandle;
import com.omnibus.domain.door.current.CurrentPaint;
import com.omnibus.domain.door.current.CurrentSign;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.domain.users.Users;
import com.omnibus.infra.exception.BadRequestException;
import com.omnibus.web.rest.door.dto.RetrievedCurrentSign;
import com.omnibus.web.rest.door.dto.nested.request.CurrentSignRequest;
import com.omnibus.web.rest.door.dto.request.DoorRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DoorFacade {

    private final DoorDecorationService doorDecorationService;

    private final DoorService doorService;

    private final UserService userService;

    //유저 정보를 찾아서 개인 문을 조회
    //문이 존재하지 않으면 새로 생성 
    public Door findMyDoorOrDefault(final String userId){
        //유저 검증
        Users user = userService.findUser(userId);
        
        if(!doorService.existsDoorForUser(userId)){
            Door defaultDoor = doorService.createDoor(DoorRequest.toDefault(userId).toEntity());
            user.setRelationShip(defaultDoor);
            return doorService.updateDoor(defaultDoor);
        }
        else{
            return findDoorForUser(userId);
        }
    }

    public Door findDoor(final String doorId){
        return doorService.findDoor(doorId);
    }

    public List<RetrievedCurrentSign> retrievedCurrentSigns(Door door){
        if(door.getCurrentDoorDecoration() instanceof CurrentSign currentSign){
            if(currentSign.getSign().keySet().isEmpty()){
                return Collections.emptyList();
            }
             return currentSign.getSign().entrySet().stream()
                                                          .map( entry -> 
                                                            RetrievedCurrentSign.builder()
                                                                                .sign( (Sign)doorDecorationService.findDoorDecoration(entry.getKey().toString()))
                                                                                .currentSignSettings(entry.getValue())
                                                                                .build()).toList();  
        }
        throw new BadRequestException("예기치 못한 오류가 발생했어요.");                                                   
    }

    public Door findDoorForUser(final String userId){
        return doorService.findDoorForUser(userId);
    }

    public List<Door> findDoors(){
        return doorService.findDoors(); 
    }

    public Door createDoor(DoorRequest doorRequest){
        Door door = doorRequest.toEntity();

        if(Objects.nonNull(doorRequest.currentHandleRequest().handleId())){
            if(door.getCurrentDoorDecoration() instanceof CurrentHandle currentHandle){
                door = door.toBuilder()
                .currentDoorDecoration(
                    currentHandle.toBuilder()
                      .handle((Handle)doorDecorationService.findDoorDecoration(doorRequest.currentHandleRequest().handleId()))
                      .currentHandleSettings(doorRequest.currentHandleRequest().toSettings())
                      .build()
                )
                .build();
            }
            else{
                throw new BadRequestException("예기치 못한 오류가 발생했어요.");          
            }
        }
        if(Objects.nonNull(doorRequest.currentPaintRequest().paintId())){
            if(door.getCurrentDoorDecoration() instanceof CurrentPaint currentPaint){
                door = door.toBuilder()
                .currentDoorDecoration(
                 currentPaint.toBuilder()
                     .paint((Paint)doorDecorationService.findDoorDecoration(doorRequest.currentPaintRequest().paintId()))
                     .currentPaintSettings(doorRequest.currentPaintRequest().toSettings())
                     .build()
                )
                .build();
            }
            else{
                throw new BadRequestException("예기치 못한 오류가 발생했어요.");       
            }
        }
        if(!doorRequest.currentSignRequest().isEmpty() && !doorRequest.currentSignRequest().stream().filter(current -> Objects.nonNull(current.signId())).toList().isEmpty()){
            door = door.toBuilder()
                       .currentDoorDecoration(
                            CurrentSignRequest.toEntity(doorRequest.currentSignRequest())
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
