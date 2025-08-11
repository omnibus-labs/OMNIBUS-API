package com.omnibus.service;

import org.springframework.stereotype.Service;

import com.omnibus.domain.Assets;
import com.omnibus.dto.assets.AssetsRequest;
import com.omnibus.repository.AssetsRepository;
import com.omnibus.utils.AssetsUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AssetService {

    private final AssetsRepository assetsRepository;

    public Assets createAssets(final HttpServletRequest request,final AssetsRequest assetsRequest){
        AssetsUtil.save(assetsRequest);
        return assetsRepository.save(assetsRequest.toEntity());
    }

    public byte[] loadAssets(final String path){
        return AssetsUtil.load(assetsRepository.findByEncryptFileName(path).get().getFileName())
                         .orElseThrow(()-> new UnsupportedOperationException("아직 구현중입니다!"));

    }
}
