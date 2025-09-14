package com.omnibus.web.rest.door.dto;

import java.util.Map;

import com.omnibus.web.rest.door.dto.request.DoorDecorationPatchRequest;
import com.omnibus.web.rest.door.dto.request.DoorDecorationRequest;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Builder
@Getter
@RequiredArgsConstructor
public final class DecorationAssets {

    private final Map<String, String> variants;

    private final String previewAssetsId;

    private final String signAssetsId;

    public static DecorationAssets of(DoorDecorationRequest doorDecorationRequest){
        return DecorationAssets.builder()
                               .variants(doorDecorationRequest.variants())
                               .previewAssetsId(doorDecorationRequest.previewAssetsId())
                               .signAssetsId(doorDecorationRequest.signAssetsId())
                               .build();
    }

    public static DecorationAssets of(DoorDecorationPatchRequest doorDecorationPatchRequest){
        return DecorationAssets.builder()
                               .variants(doorDecorationPatchRequest.variants())
                               .previewAssetsId(doorDecorationPatchRequest.previewAssetsId())
                               .signAssetsId(doorDecorationPatchRequest.signAssetsId())
                               .build();
    }
}
