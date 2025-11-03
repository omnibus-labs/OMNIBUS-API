package com.omnibus.infrastructure.impl.service.door_decoration.usecase;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.door_decoration.GetDoorDecorationService;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.repository.DoorDecorationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetDoorDecorationUseCase implements GetDoorDecorationService{

    private final DoorDecorationRepository doorDecorationRepository;

    @Override
    @Transactional(readOnly = true)
    public DoorDecoration execute(String doorDecorationId) {
        return doorDecorationRepository.findById(UUID.fromString(doorDecorationId))
                                           .orElseThrow(() -> new BadRequestException("등록된 문 꾸미기 아이템이 아닙니다."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoorDecoration> execute() {
        return doorDecorationRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoorDecoration> execute(Collection<String> ids) {
        return doorDecorationRepository.findByIdIn(ids.stream().map(UUID::fromString).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public <T extends DoorDecoration> T execute(String doorDecorationId, Class<T> classInstance) {
        final UUID id = UUID.fromString(doorDecorationId);
        DoorDecoration doorDecoration = doorDecorationRepository.findById(id)
                                                                .orElseThrow(() -> new BadRequestException("등록된 문 꾸미기 아이템이 아닙니다."));

        if(classInstance.isInstance(doorDecoration)){
            return classInstance.cast(doorDecoration);
        }
        
        throw new BadRequestException("해당 타입의 문 꾸미기 아이템이 아닙니다.");
    }

    @Override
    @Transactional(readOnly = true)
    public <T extends DoorDecoration> List<T> findDoorDecorations(Collection<String> ids, Class<T> classInstance) {
        List<UUID> convertUuids = ids.stream().map(UUID::fromString).toList();

        List<DoorDecoration> doorDecorations = doorDecorationRepository.findByIdIn(convertUuids);
        
        doorDecorations.stream().forEach(doorDecoration -> {
            if(classInstance.isInstance(doorDecorations)){
                throw new BadRequestException("해당 타입의 문 꾸미기 아이템이 아닙니다.");
            }
        });
        
        return doorDecorations.stream().map(doorDecoration -> classInstance.cast(doorDecoration)).collect(Collectors.toList());
    }

}
