package com.omnibus.application.doodles;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.doodles.Doodles;
import com.omnibus.infrastructure.persistence.DoodlesRepository;
import com.omnibus.presentation.rest.doodles.dto.DoodlesRequest;
import com.omnibus.presentation.rest.doodles.dto.nested.DoodleContentRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class DoodleService {

    private final DoodlesRepository doodlesRepository;

    public Doodles createDoodle(Doodles doodles){
        return doodlesRepository.save(doodles);
    }

    public List<Doodles> createDoodles(List<Doodles> doodles){
        return doodlesRepository.saveAll(doodles);
    }
    
}
