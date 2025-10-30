package com.omnibus.presentation.rest.door_decoration.dto;

import java.util.Map;

import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;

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
                               .variants(doorDecorationRequest.handleRequest().variants())
                               .previewAssetsId(doorDecorationRequest.previewAssetsId())
                               .signAssetsId(doorDecorationRequest.signRequet().signAssetsId())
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
