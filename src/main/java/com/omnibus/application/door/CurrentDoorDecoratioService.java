package com.omnibus.application.door;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.door.CurrentDoorDecoration;
import com.omnibus.infra.repository.CurrentDoorDecorationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CurrentDoorDecoratioService {

    private final CurrentDoorDecorationRepository currentDoorDecorationRepository;

    public CurrentDoorDecoration save(final CurrentDoorDecoration currentDoorDecoration){
        return currentDoorDecorationRepository.save(currentDoorDecoration);
    }
    
}
