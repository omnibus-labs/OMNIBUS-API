package com.omnibus.application.door.facade;

import java.util.Collections;
import java.util.List;
import java.util.Objects;


import org.springframework.stereotype.Component;

import com.omnibus.application.door.CurrentDoorDecoratioService;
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

        if(Objects.nonNull(doorRequest.currentHandleRequest().handleId())){
                CurrentHandle currentHandle =  CurrentHandle.builder()
                                                            .door(door)
                                                            .handle(
                                                               (Handle) doorDecorationService.findDoorDecoration(doorRequest.currentHandleRequest().handleId())
                                                            )
                                                            .currentHandleSettings(doorRequest.currentHandleRequest().toEntity())
                                                            .build();     
            
                currentDoorDecoratioService.save(currentHandle);
                door.setRelationShip(currentHandle);
        }
        
        if(Objects.nonNull(doorRequest.currentPaintRequest().paintId())){
            CurrentPaint currentPaint;
            if(Objects.isNull(door.getCurrentDoorDecoration())){
                currentPaint = CurrentPaint.builder()
                                            .door(door)
                                            .paint(
                                                (Paint) doorDecorationService.findDoorDecoration(doorRequest.currentPaintRequest().paintId())
                                            )
                                            .currentPaintSettings(doorRequest.currentPaintRequest().toEntity())
                                            .build();
                currentDoorDecoratioService.save(currentPaint);
                door.setRelationShip(currentPaint);
            }
            else{
                currentPaint = ((CurrentPaint)door.getCurrentDoorDecoration())
                                                  .toBuilder()
                                                  .paint(
                                                      (Paint) doorDecorationService.findDoorDecoration(doorRequest.currentPaintRequest().paintId())
                                                  )
                                                  .currentPaintSettings(doorRequest.currentPaintRequest().toEntity())
                                                  .build();

            }
            currentDoorDecoratioService.save(currentPaint);
            door.setRelationShip(currentPaint);
        }

        if(doorRequest.existsCurrentSignRequest()){
            CurrentSign currentSign;
            if(Objects.nonNull(door.getCurrentDoorDecoration())){
                currentSign = doorRequest.toCurrentSignEntity();
            }
            else{
                currentSign = ((CurrentSign)door.getCurrentDoorDecoration())
                                                .toBuilder()
                                                .sign(doorRequest.toCurrentSign())
                                                .build();
            }
            currentDoorDecoratioService.save(currentSign);
            door.setRelationShip(currentSign);
        }
        
        return doorService.updateDoor(door);
    }
}
