package com.omnibus.application.interior.usecase;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.interior.Interior;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.repository.InteriorRepository;

@Service
@RequiredArgsConstructor
public class GetInteriorUseCase {

    private final InteriorRepository interiorRepository;

    @Transactional(readOnly = true)
    public Interior execute(final UUID id){
        return interiorRepository.findById(id)
                                 .orElseThrow(() -> new BadRequestException("등록된 문 꾸미기 아이템이 아닙니다."));
    }

    @Transactional(readOnly = true)
    public List<Interior> execute(){
        return interiorRepository.findAll();
    }

}
