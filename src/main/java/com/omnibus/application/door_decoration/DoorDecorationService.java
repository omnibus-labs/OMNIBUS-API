package com.omnibus.application.door_decoration;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.domain.door_decoration.mapper.DoorDecorationMapper;
import com.omnibus.infra.exception.BadRequestException;
import com.omnibus.infra.exception.InternalServerErrorException;
import com.omnibus.infra.repository.DoorDecorationRepository;
import com.omnibus.web.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.web.rest.door_decoration.dto.request.DoorDecorationRequest;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
@Transactional
public class DoorDecorationService {

    private final DoorDecorationRepository doorDecorationRepository;
    private final DoorDecorationMapper doorDecorationMapper;

    public List<DoorDecoration> findAllDoorDecorations(){
        return doorDecorationRepository.findAll();
    }

    public <T extends DoorDecoration> T findDoorDecoration(final String doorDecorationId, Class<T> classInstance){
        try{
            final UUID id = UUID.fromString(doorDecorationId);
            DoorDecoration doorDecoration = doorDecorationRepository.findById(id)
                                                                    .orElseThrow(() -> new BadRequestException("등록된 문 꾸미기 아이템이 아닙니다."));
            if(isRightType(doorDecoration, classInstance)){
                return classInstance.cast(doorDecoration);
            }

            throw new BadRequestException("해당 타입의 문 꾸미기 아이템이 아닙니다.");
            
        }
        catch(Exception exception){
            throw new BadRequestException("올바른 ID값이 아닙니다.");
        }
    }


    public DoorDecoration findDoorDecoration(final String doorDecorationId){
        try{
            return doorDecorationRepository.findById(UUID.fromString(doorDecorationId))
                                           .orElseThrow(() -> new BadRequestException("등록된 문 꾸미기 아이템이 아닙니다."));
        }
        catch(Exception exception){
            throw new BadRequestException("올바른 ID값이 아닙니다.");
        }
    }

    
    public <T extends DoorDecoration> List<T> findDoorDecorations(final Collection<String> ids, Class<T> classInstance){
        try{
            List<UUID> convertUuids = ids.stream().map(UUID::fromString).toList();

            List<DoorDecoration> doorDecorations = doorDecorationRepository.findByIdIn(convertUuids);

            System.out.println("dasf " + doorDecorations.size());
            System.out.println(classInstance.getSimpleName());
            
            doorDecorations.stream().forEach(doorDecoration -> {
                if(!isRightType(doorDecoration, classInstance)){
                    throw new BadRequestException("해당 타입의 문 꾸미기 아이템이 아닙니다.");
                }
            });

            return doorDecorations.stream().map(doorDecoration -> classInstance.cast(doorDecoration)).toList();
        }
        catch(Exception exception){
            throw new BadRequestException("올바른 ID값이 아닙니다.");
        }
    }

    public List<DoorDecoration> findDoorDecorations(final Collection<String> ids){
        try{
            List<UUID> convertUuids = ids.stream().map(UUID::fromString).toList();

            return doorDecorationRepository.findByIdIn(convertUuids);
        }
        catch(Exception exception){
            throw new BadRequestException("올바른 ID값이 아닙니다.");
        }
    }

    public DoorDecoration patchDoorDecoration(final DoorDecoration findDoorDecoration, DoorDecorationPatchRequest doorDecorationRequest){

        if(findDoorDecoration instanceof Paint){
            doorDecorationMapper.paintPatchMap((Paint)findDoorDecoration, doorDecorationRequest);
            return findDoorDecoration;
        }
        else if(findDoorDecoration instanceof Handle){
            doorDecorationMapper.handlePatchMap((Handle)findDoorDecoration, doorDecorationRequest);
            return findDoorDecoration;
        }
        else if(findDoorDecoration instanceof Sign){
            doorDecorationMapper.signPatchMap((Sign)findDoorDecoration, doorDecorationRequest);
            return findDoorDecoration;
        }
        else{
            throw new InternalServerErrorException("예기치 못한 오류가 발생했어요. [service]");
        }
    }

    public DoorDecoration createDoorDecoration(DoorDecoration doorDecoration){
        return doorDecorationRepository.save(doorDecoration);
    }

    public DoorDecoration createDoorDecoration(DoorDecorationRequest doorDecorationRequest){
        return doorDecorationRepository.save(doorDecorationRequest.toEntity());
    }
    
    public void deleteDoorDecorations(){
        doorDecorationRepository.deleteAll();
    }

    public void deleteDoorDecoration(final String id){
        DoorDecoration doorDecoration = findDoorDecoration(id);
        doorDecorationRepository.delete(doorDecoration);
    }
    
    private boolean isRightType(DoorDecoration doorDecoration, Class<? extends DoorDecoration> classInstance){
        if(classInstance.getSimpleName().equalsIgnoreCase("paint") && doorDecoration.getDoorElementType().equalsIgnoreCase("paint")){
            return true;
        }
        else if(classInstance.getSimpleName().equalsIgnoreCase("handle") && doorDecoration.getDoorElementType().equalsIgnoreCase("handle")){
            return true;
        }
        else if(classInstance.getSimpleName().equalsIgnoreCase("sign") && doorDecoration.getDoorElementType().equalsIgnoreCase("sign")){
            return true;
        }
        
        return false;
    }
}
