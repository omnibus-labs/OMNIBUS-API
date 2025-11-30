package umonaz.omnibus.door;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.door.Door;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.persistence.door.DoorRepository;
import com.omnibus.presentation.rest.door.dto.DoorPage;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.rdb.command.PageCommand;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoorService {

    private final DoorRepository doorRepository;

    @Transactional
    public Door createDoor(final Door door){
        return doorRepository.save(door);
    }

    @Transactional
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

    public Page<Door> findDoors(final PageCommand doorPage){
        return doorRepository.findPagingAll(doorPage.getPage(), doorPage.sort());
    }

    public Boolean existsDoorForUser(final String userId){
        return doorRepository.existsByUserId(UUID.fromString(userId));
    }

    public List<Door> findDoors(){
        return doorRepository.findAll();
    }

}
