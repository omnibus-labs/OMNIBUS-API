package umonaz.omnibus.door.usecase;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.service.decoration.GetDoorDecorationService;
import umonaz.omnibus.door.repository.DoorDecorationRepository;

@Service
@RequiredArgsConstructor
public class GetDoorDecorationUseCase implements GetDoorDecorationService{

    private final DoorDecorationRepository doorDecorationRepository;

    @Override
    @Transactional(readOnly = true)
    public DoorDecoration execute(UUID doorDecorationId) {
        return doorDecorationRepository.findById(doorDecorationId)
                                       .orElseThrow(() -> new UnsupportedOperationException("등록된 문 꾸미기 아이템이 아닙니다."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoorDecoration> execute() {
        return doorDecorationRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoorDecoration> execute(Collection<UUID> ids) {
        return doorDecorationRepository.findByIdIn(ids);
    }

    @Override
    @Transactional(readOnly = true)
    public <T extends DoorDecoration> T execute(UUID doorDecorationId, Class<T> classInstance) {
        DoorDecoration doorDecoration = doorDecorationRepository.findById(doorDecorationId)
                                                                .orElseThrow(() -> new UnsupportedOperationException("등록된 문 꾸미기 아이템이 아닙니다."));

        
        if(classInstance.isInstance(doorDecoration)){
            return classInstance.cast(doorDecoration);
        }
        
        throw new UnsupportedOperationException("해당 타입의 문 꾸미기 아이템이 아닙니다.");
    }

    @Override
    @Transactional(readOnly = true)
    public <T extends DoorDecoration> List<T> execute(Collection<UUID> ids, Class<T> classInstance) {
        List<DoorDecoration> doorDecorations = doorDecorationRepository.findByIdIn(ids);
        
        doorDecorations.stream().forEach(doorDecoration -> {
            if(classInstance.isInstance(doorDecorations)){
                throw new UnsupportedOperationException("해당 타입의 문 꾸미기 아이템이 아닙니다.");
            }
        });
        
        return doorDecorations.stream().map(doorDecoration -> classInstance.cast(doorDecoration)).collect(Collectors.toList());
    }

}
