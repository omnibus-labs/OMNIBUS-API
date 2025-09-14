package com.omnibus.application.assets;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.omnibus.core.assets.AssetsUtil;
import com.omnibus.domain.assets.Assets;
import com.omnibus.infra.exception.BadRequestException;
import com.omnibus.infra.exception.InternalServerErrorException;
import com.omnibus.infra.repository.AssetsRepository;
import com.omnibus.web.rest.assets.dto.AssetsRequest;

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
        try{
            return assetsRepository.findById(UUID.fromString(id))
                               .orElseThrow(()-> new BadRequestException("등록된 파일이 아닙니다"));
        }
        catch(Exception exception){
            throw new BadRequestException("올바른 ID값이 아닙니다.");
        }
    }

    public List<Assets> findAssets(final Set<String> assets){
        try{
            return assetsRepository.findByIdIn(
                assets
                .stream()
                .map(UUID::fromString)
                .collect(Collectors.toList())
            );
        }
        catch(Exception exception){
            throw new BadRequestException("올바르지 않는 ID값이 존재합니다.");
        }
    }

    public Assets createAssets(final AssetsRequest assetsRequest){
        try {
            AssetsUtil.save(assetsRequest);
        } catch (IOException e) {
            throw new InternalServerErrorException("파일 저장 중 오류가 발생했습니다");
        }
        return assetsRepository.save(assetsRequest.toEntity());
    }

    public Assets findAssetsByEncryptFileName(final String path){
        return assetsRepository.findByEncryptFileName(path).get();
    }
    
    public Assets findAssetsByFileName(final String fileName){
        return assetsRepository.findByFileName(fileName)
                               .orElseThrow(() -> new BadRequestException("파일을 찾을 수 없습니다: " + fileName));
    }
    
    /**
     * 파일명으로 Assets URL을 바로 반환하는 편의 메서드
     * 
     * @param fileName 파일명
     * @return 암호화된 전체 URL
     */
    public String getAssetUrl(final String fileName) {
        return findAssetsByFileName(fileName).getFullUrl();
    }

    public StreamingResponseBody streamingAssets(final Assets assets,final String path){
        String uuidFileName = assets.getFileName();
        try {
            return AssetsUtil.streaming(uuidFileName);
        } catch (IOException e) {
            throw new InternalServerErrorException("파일 스트리밍 중 오류가 발생했습니다");
        }
    }

    public byte[] loadAssets(final String path){
        try {
            return AssetsUtil.load(assetsRepository.findByEncryptFileName(path).orElseThrow().getFileName());
        } catch ( NoSuchElementException |IOException e) {
            throw new InternalServerErrorException("파일 로딩 중 오류가 발생했습니다");
        }

    }
}