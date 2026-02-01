package umonaz.omnibus.door.facade;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.DoorService;
import umonaz.omnibus.door.rdb.command.DoorCommand;
import umonaz.omnibus.door.rdb.command.PageCommand;
import umonaz.omnibus.door.rdb.command.param.CurrentSignParam;
import umonaz.omnibus.door.rdb.core.vo.door.CurrentSignSetting;
import umonaz.omnibus.door.rdb.entity.Door;
import umonaz.omnibus.door.rdb.entity.current.CurrentDoorDecoration;
import umonaz.omnibus.door.rdb.entity.current.CurrentSign;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.rdb.service.decoration.DoorDecorationService;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

@Component
@RequiredArgsConstructor
@Transactional
public class DoorFacade {

    private final DoorDecorationService doorDecorationService;

    private final DoorService doorService;

    private final UserFacade userService;

    //유저 정보를 찾아서 개인 문을 조회
    //문이 존재하지 않으면 새로 생성 
    public Door findMyDoorOrDefault(final String userId){
        //유저 검증
        Users user = userService.findUser(userId);
        
        if(Objects.isNull(user.getDoor())){
            return createDoor(DoorCommand.toDefault(userId), user);
        }
        else{
            return user.getDoor();
        }
    }

    public Page<Door> findDoors(PageCommand doorPage){
        return doorService.findDoors(doorPage);
    }

    //유저 정보를 찾아서 개인 문을 패치
    //문이 존재하지 않으면 새로 생성 
    public Door patchMyDoor(DoorCommand doorRequest,String userId){
        //문 조회
        Users user = userService.findUser(userId);
        if(Objects.isNull(user.getDoor())){
            throw new UnsupportedOperationException("문이 존재하지 않습니다.");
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

    public Door createDoor(DoorCommand doorRequest, Users user){
        Door door = Door.builder()
                        .user(user)
                        .build();

        CurrentDoorDecoration currentDoorDecoration = CurrentDoorDecoration.builder()
                                                                           .door(door)
                                                                           .build();

        userService.updateUser(user.setRelationShip(door,currentDoorDecoration));
        return user.getDoor();
    }

    public Door patchDoor(Door door,DoorCommand doorRequest){
        CurrentDoorDecoration currentDoorDecoration = door.getCurrentDoorDecoration();

        if(doorRequest.existsCurrentHandle()){
            Handle handle = doorDecorationService.findDoorDecoration(doorRequest.currentHandleParam().handleId(), Handle.class);

            currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                         .handle(handle)
                                                         .currentHandleSettings(doorRequest.currentHandleParam().toEntity(handle))
                                                         .build();

        }

        if(doorRequest.existsCurrentPaint()){
            Paint paint = doorDecorationService.findDoorDecoration(doorRequest.currentPaintParam().paintId(), Paint.class);
 
            currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                         .paint(paint)
                                                         .currentPaintSettings(doorRequest.currentPaintParam().toEntity(paint))
                                                         .build();
        }

        if(doorRequest.existsCurrentSignRequest()){

            List<CurrentSign> currentSigns = findCurrentSigns(doorRequest.currentSignParam(), currentDoorDecoration);

            currentDoorDecoration = currentDoorDecoration.toBuilder()
                                                         .signs(currentSigns)
                                                         .build();
            
        }

        return doorService.updateDoor(door.setRelationShip(currentDoorDecoration));
    }

    public List<CurrentSign> findCurrentSigns(final Set<CurrentSignParam> currentSignRequests, final CurrentDoorDecoration currentDoorDecoration){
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
