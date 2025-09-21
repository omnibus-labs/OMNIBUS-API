package com.omnibus.application.door;

import org.springframework.stereotype.Service;

import com.omnibus.infra.repository.DoorRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class DoorService {

    private final DoorRepository doorRepository;

    
}
