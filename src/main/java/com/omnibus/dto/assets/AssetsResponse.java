package com.omnibus.dto.assets;

import com.omnibus.domain.Assets;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class AssetsResponse {

    private final String id;

    private final String contentType;
    
    private final String url;

    public static AssetsResponse of(final String path,final Assets assets){
        return AssetsResponse.builder()
                             .id(assets.getId().toString())
                             .contentType(assets.getContentType())
                             .url(path.concat(assets.getEncryptFileName()))
                             .build();
    }

}
