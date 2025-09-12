package com.omnibus.service.door;

import org.springframework.stereotype.Service;

import com.omnibus.repository.DoorElementRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
@Transactional
public class DoorElementService {

    private final DoorElementRepository doorElementRepository;

    
}
