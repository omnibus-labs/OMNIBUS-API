package com.omnibus.presentation.rest.secrets.dto;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.omnibus.core.TimeProvider;
import com.omnibus.domain.secrets.Secrets;
import com.omnibus.presentation.rest.assets.dto.AssetsResponse;
import com.omnibus.presentation.rest.secrets.nested.Position;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public final class SecretsResponse {

    private final UUID id;

    private final String text;

    private final String type;

    private final List<AssetsResponse> assets;

    private final Position position;

    private final String createdAt;

    private final String updateAt;

    public static SecretsResponse of(Secrets secrets){
        return SecretsResponse.builder()
                              .id(secrets.getId())
                              .text(secrets.getText())
                              .type(secrets.getType().getType())
                              .assets(
                                secrets.getAssets()
                                       .stream()
                                       .map(AssetsResponse::of)
                                       .toList()
                              )
                              .position(Position.of(secrets.getPosition()))
                              .createdAt(TimeProvider.getHangulDate(secrets.getCreatedAt()))
                              .updateAt(TimeProvider.getHangulDate(secrets.getUpdatedAt()))
                              .build();             
    }
}
