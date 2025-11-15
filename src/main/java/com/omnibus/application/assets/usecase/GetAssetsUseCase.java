package com.omnibus.application.assets.usecase;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.omnibus.domain.assets.Assets;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.persistence.assets.AssetsRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetAssetsUseCase {

    private final AssetsRepository assetsRepository;

    @Transactional(readOnly = true)
    public List<Assets> execute(){

        return assetsRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Assets execute(final UUID id){
        return assetsRepository.findById(id)
                               .orElseThrow(()-> new BadRequestException("등록된 파일이 아닙니다"));
    }

    @Transactional(readOnly = true)
    public List<Assets> execute(final Collection<UUID> assets){
        return assetsRepository.findByIdIn(assets);
    }
}
