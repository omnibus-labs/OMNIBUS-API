package com.omnibus.application.door.facade;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.omnibus.application.door.DoorService;
import com.omnibus.application.users.UserService;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentDoorDecoration;
import com.omnibus.domain.door.current.CurrentSign;
import com.omnibus.domain.door.decoration.Handle;
import com.omnibus.domain.door.decoration.Paint;
import com.omnibus.domain.door.decoration.Sign;
import com.omnibus.domain.door.vo.CurrentSignSetting;
import com.omnibus.domain.users.Users;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.presentation.rest.door.dto.DoorPage;
import com.omnibus.presentation.rest.door.dto.nested.request.CurrentSignRequest;
import com.omnibus.presentation.rest.door.dto.request.DoorRequest;
import com.omnibus.presentation.rest.door_decoration.service.DoorDecorationService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional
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
            return user.getDoor();
        }
    }

    public Page<Door> findDoors(DoorPage doorPage){
        return doorService.findDoors(doorPage);
    }

    //유저 정보를 찾아서 개인 문을 패치
    //문이 존재하지 않으면 새로 생성 
    public Door patchMyDoor(DoorRequest doorRequest,String userId){
        //문 조회
        Users user = userService.findUser(userId);
        if(Objects.isNull(user.getDoor())){
            throw new BadRequestException("문이 존재하지 않습니다.");
        }
        return patchDoor(user.getDoor(),doorRequest);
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

        CurrentDoorDecoration currentDoorDecoration = CurrentDoorDecoration.builder()
                                                                           .door(door)
                                                                           .build();

        userService.updateUser(user.setRelationShip(door,currentDoorDecoration));
        return user.getDoor();
    }

    public Door patchDoor(Door door,DoorRequest doorRequest){
        CurrentDoorDecoration currentDoorDecoration = door.getCurrentDoorDecoration();

        if(doorRequest.existsCurrentHandle()){
            Handle handle = doorDecorationService.findDoorDecoration(doorRequest.currentHandleRequest().handleId(), Handle.class);

            currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                         .handle(handle)
                                                         .currentHandleSettings(doorRequest.currentHandleRequest().toEntity(handle))
                                                         .build();

        }

        if(doorRequest.existsCurrentPaint()){
            Paint paint = doorDecorationService.findDoorDecoration(doorRequest.currentPaintRequest().paintId(), Paint.class);
 
            currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                         .paint(paint)
                                                         .currentPaintSettings(doorRequest.currentPaintRequest().toEntity(paint))
                                                         .build();
        }

        if(doorRequest.existsCurrentSignRequest()){

            List<CurrentSign> currentSigns = findCurrentSigns(doorRequest.currentSignRequest(), currentDoorDecoration);

            currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                         .signs(currentSigns)
                                                         .build();
            
        }

        return doorService.updateDoor(door.setRelationShip(currentDoorDecoration));
    }

    public List<CurrentSign> findCurrentSigns(final Set<CurrentSignRequest> currentSignRequests, final CurrentDoorDecoration currentDoorDecoration){
        Map<UUID, CurrentSignSetting> currentSigns = currentSignRequests.stream()
                                                                         .collect(Collectors.toMap(
                                                                            currentSignRequest -> UUID.fromString(currentSignRequest.signId()),
                                                                            currentSignRequest -> currentSignRequest.toEntity()));

        List<Sign> findSigns = doorDecorationService.findDoorDecorations(currentSignRequests.stream().map(currentSignRequest -> currentSignRequest.signId()).collect(Collectors.toList()), Sign.class);

        return findSigns.stream()
                        .map(findSign -> CurrentSign.of(findSign, currentDoorDecoration, currentSigns.get(findSign.getId())))
                        .collect(Collectors.toList());
    }
}
