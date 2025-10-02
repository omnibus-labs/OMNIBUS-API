package com.omnibus.application.door;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.omnibus.domain.door.Door;
import com.omnibus.infra.exception.BadRequestException;
import com.omnibus.infra.repository.DoorRepository;
import com.omnibus.web.rest.door.constant.DoorSortBy;
import com.omnibus.web.rest.door.dto.DoorPage;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class DoorService {

    private final DoorRepository doorRepository;

    public Door createDoor(final Door door){
        return doorRepository.save(door);
    }

    public Door updateDoor(final Door door){
        return doorRepository.save(door);
    }

    public Door findDoor(final String doorId){
        return doorRepository.findById(UUID.fromString(doorId))
                             .orElseThrow(() -> new BadRequestException("등록된 문이 아닙니다."));
    }

    public Door findDoorForUser(final String userId){
        return doorRepository.findByUserId(UUID.fromString(userId))
                             .orElseThrow(() -> new BadRequestException("등록된 문이 아닙니다."));
    }

    public List<Door> findDoors(final Collection<String> doorIds){
        return doorRepository.findByIdIn(doorIds.stream().map(arg -> UUID.fromString(arg)).toList());
    }

    public Page<Door> findDoors(final DoorPage doorPage){
        if(doorPage.isRandom()){
            return doorRepository.findAllRandomly(doorPage.getPage());
        }
        else{
            return doorRepository.findAll(doorPage.getPage());
        }
    }

    public Boolean existsDoorForUser(final String userId){
        return doorRepository.existsByUserId(UUID.fromString(userId));
    }

    public List<Door> findDoors(){
        return doorRepository.findAll();
    }

}
