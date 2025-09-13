package com.omnibus.web.rest.assets.dto;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import com.omnibus.core.Sha256Util;
import com.omnibus.core.assets.AssetsUtil;
import com.omnibus.domain.assets.Assets;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@RequiredArgsConstructor
@Builder
@ToString
public class AssetsRequest {
    private final MultipartFile file;
    private final String contentType;
    private final String uuidFileName;
    private final String encryptFileName;
    private final String fullUrl;

    public static AssetsRequest of(MultipartFile file, final HttpServletRequest request){
        final String createUuidFileName = UUID.randomUUID().toString().concat(file.getOriginalFilename());
        final String encryptFileName = Sha256Util.encrypt(createUuidFileName);
        return AssetsRequest.builder()
                           .file(file)
                           .contentType(file.getContentType())
                           .uuidFileName(createUuidFileName)
                           .encryptFileName(encryptFileName)
                           .fullUrl(AssetsUtil.getPath(file,request).concat(encryptFileName))
                           .build();
    }

    public Assets toEntity(){
        return Assets.builder()
                     .contentType(contentType)
                     .fileName(uuidFileName)
                     .encryptFileName(encryptFileName)
                     .fullUrl(fullUrl)
                     .build();
    }

}
