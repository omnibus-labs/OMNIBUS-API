package com.omnibus.presentation.rest.doodles.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.doodles.Doodles;
import com.omnibus.presentation.rest.doodles.dto.nested.DoodleContentResponse;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder
@RequiredArgsConstructor
public final class DoodlesResponse {

    @JsonProperty("id")
    private final String doodleId;

    private final String authorUserId;

    private final List<DoodleContentResponse> doodleResponses;

    private final String createdAt;

    public static DoodlesResponse of(final Doodles doodles){
        return DoodlesResponse.builder()
                              .doodleId(doodles.getId().toString())
                              .authorUserId(doodles.getAuthorUser().getId().toString())
                              .doodleResponses(DoodleContentResponse.of(doodles.getDoodleContents()))
                              .createdAt(doodles.getCreatedAt().toString())
                              .build();
    }
}