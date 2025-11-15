package com.omnibus.application.interior.usecase;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.interior.Interior;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.persistence.InteriorRepository;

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
    public <T extends Interior> T execute(final UUID id, Class<T> classInstance){
        Interior interior = execute(id);
        
        if(classInstance.isInstance(interior)){
            return classInstance.cast(interior);
        }

        throw new BadRequestException("해당 아이템은 올바른 타입이 아닙니다.");
    }

    @Transactional(readOnly = true)
    public <T extends Interior> List<T> execute(final List<UUID> ids, Class<T> classInstance){
        
        List<Interior> interiors = interiorRepository.findByIdIn(ids);

        List<T> castInteriors = interiors.stream()
                                         .map(interior -> {
                                                if(!classInstance.isInstance(interior)){
                                                    throw new BadRequestException("해당 아이템은 올바른 타입이 아닙니다.");
                                                }
                                                return classInstance.cast(interior);})
                                         .collect(Collectors.toList());
        
        return castInteriors;
    }

    @Transactional(readOnly = true)
    public List<Interior> execute(){
        return interiorRepository.findAll();
    }

}
