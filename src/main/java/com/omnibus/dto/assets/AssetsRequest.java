package com.omnibus.dto.assets;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import com.omnibus.domain.Assets;
import com.omnibus.utils.Sha256Util;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public class AssetsRequest {
    private final MultipartFile file;
    private final String contentType;
    private final String uuidFileName;
    private final String encryptFileName;

    public static AssetsRequest of(MultipartFile file){
        final String createUuidFileName = UUID.randomUUID().toString() + file.getName();

        return AssetsRequest.builder()
                           .file(file)
                           .contentType(file.getContentType())
                           .uuidFileName(createUuidFileName)
                           .encryptFileName(Sha256Util.encrypt(createUuidFileName))
                           .build();
    }

    public Assets toEntity(){
        return Assets.builder()
                     .contentType(contentType)
                     .fileName(uuidFileName)
                     .encryptFileName(encryptFileName)
                     .build();
    }

}
