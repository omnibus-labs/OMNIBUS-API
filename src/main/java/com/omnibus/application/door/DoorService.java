package com.omnibus.application.door;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.omnibus.domain.door.CurrentDoorDecoration;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentPaint;
import com.omnibus.infra.exception.BadRequestException;
import com.omnibus.infra.repository.CurrentDoorDecorationRepository;
import com.omnibus.infra.repository.DoorRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class DoorService {

    private final DoorRepository doorRepository;

    public Door createDoor(final Door door){
        door.setRelationShip();
        return doorRepository.save(door);
    }

    public Door updateDoor(final Door door){
        return doorRepository.save(door);
    }

    public Door findDoor(final String doorId){
        try{
            return doorRepository.findById(UUID.fromString(doorId))
                                 .orElseThrow(() -> new BadRequestException("등록된 문이 아닙니다."));
        }
        catch(Exception exception){
            throw new BadRequestException("올바른 ID값이 아닙니다.");
        }
    }

    public Boolean existsDoorForUser(final String userId){
        return doorRepository.existsByUserId(UUID.fromString(userId));
    }

    public Door findDoorForUser(final String userId){
        try{
            return doorRepository.findByUserId(UUID.fromString(userId))
                                 .orElseThrow(() -> new BadRequestException("등록된 문이 아닙니다."));
        }
        catch(Exception exception){
            throw new BadRequestException("올바른 ID값이 아닙니다.");
        }
    }


    public List<Door> findDoors(){
        return doorRepository.findAll();
    }

}
