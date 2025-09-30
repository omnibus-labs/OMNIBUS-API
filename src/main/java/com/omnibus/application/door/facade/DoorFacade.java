package com.omnibus.application.door.facade;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.omnibus.application.door.DoorService;
import com.omnibus.application.door_decoration.DoorDecorationService;
import com.omnibus.application.users.UserService;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentDoorDecoration;
import com.omnibus.domain.door.current.CurrentSign;
import com.omnibus.domain.door.vo.CurrentSignSettings;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.domain.users.Users;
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
        
        if(Objects.isNull(user.getDoor())){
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

    public Door patchDoor(Door door,DoorRequest doorRequest){
        CurrentDoorDecoration currentDoorDecoration = door.getCurrentDoorDecoration();

        if(doorRequest.existsCurrentHandle()){
            Handle handle = doorDecorationService.findDoorDecoration(doorRequest.currentHandleRequest().handleId(), Handle.class);
            
            if(Objects.isNull(currentDoorDecoration)){
                currentDoorDecoration = CurrentDoorDecoration.of(handle, door, doorRequest.currentHandleRequest().toEntity());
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
                                                             .signs(findCurrentSigns(doorRequest.currentSignRequest(), currentDoorDecoration))
                                                             .door(door)
                                                             .build();

            }
            else{
                currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                             .signs(findCurrentSigns(doorRequest.currentSignRequest(), currentDoorDecoration))
                                                             .build();
            }

            door.setRelationShip(currentDoorDecoration);              
        }
        
        return doorService.updateDoor(door);
    }

    public List<CurrentSign> findCurrentSigns(final Set<CurrentSignRequest> currentSignRequests, final CurrentDoorDecoration currentDoorDecoration){
        Map<UUID, CurrentSignSettings> currentSigns = currentSignRequests.stream()
                                                                         .collect(Collectors.toMap(
                                                                            currentSignRequest -> UUID.fromString(currentSignRequest.signId()),
                                                                            currentSignRequest -> currentSignRequest.toEntity()));

        System.out.println("dasf " + currentSigns.size());
        List<Sign> findSigns = doorDecorationService.findDoorDecorations(currentSignRequests.stream().map(currentSignRequest -> currentSignRequest.signId()).toList(), Sign.class);


        return findSigns.stream()
                        .map(findSign -> CurrentSign.builder()
                                                    .sign(findSign)
                                                    .currentDoorDecoration(currentDoorDecoration)
                                                    .currentSignSetting(currentSigns.get(findSign.getId()))
                                                    .build()
                            )
                        .toList();
    }
}
