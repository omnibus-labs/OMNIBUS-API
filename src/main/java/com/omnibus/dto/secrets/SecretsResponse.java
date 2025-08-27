package com.omnibus.dto.secrets;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.omnibus.domain.secrets.Secrets;
import com.omnibus.dto.assets.AssetsResponse;
import com.omnibus.dto.secrets.nested.Position;
import com.omnibus.utils.TimeUtil;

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
                              .createdAt(TimeUtil.getHangulDate(secrets.getCreatedAt()))
                              .updateAt(TimeUtil.getHangulDate(secrets.getUpdatedAt()))
                              .build();             
    }
}
