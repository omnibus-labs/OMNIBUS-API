package com.omnibus.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.omnibus.domain.Assets;
import com.omnibus.dto.assets.AssetsRequest;
import com.omnibus.repository.AssetsRepository;
import com.omnibus.utils.assets.AssetsUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AssetsService {

    private final AssetsRepository assetsRepository;

    public List<Assets> findAssets(){
        return assetsRepository.findAll();
    }
    
    public Assets findAssets(final String id){
        return assetsRepository.findById(UUID.fromString(id))
                               .orElseThrow(()-> new UnsupportedOperationException("아직 구현중입니다!"));
    }

    public List<Assets> findAssets(final Set<String> assets){
        return assetsRepository.findByIdIn(
            assets
            .stream()
            .map(UUID::fromString)
            .collect(Collectors.toList())
        );
    }

    public Assets createAssets(final AssetsRequest assetsRequest){
        AssetsUtil.save(assetsRequest);
        return assetsRepository.save(assetsRequest.toEntity());
    }

    public Assets findAssetsByEncryptFileName(final String path){
        return assetsRepository.findByEncryptFileName(path).get();
    }

    public StreamingResponseBody streamingAssets(final Assets assets,final String path){
        String uuidFileName = assets.getFileName();
        return AssetsUtil.streaming(uuidFileName);
    }

    public byte[] loadAssets(final String path){
        return AssetsUtil.load(assetsRepository.findByEncryptFileName(path).get().getFileName())
                         .orElseThrow(()-> new UnsupportedOperationException("아직 구현중입니다!"));

    }
}