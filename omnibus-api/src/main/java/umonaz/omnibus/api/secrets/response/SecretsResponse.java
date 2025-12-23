package umonaz.omnibus.api.secrets.response;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.api.assets.response.AssetsResponse;
import umonaz.omnibus.api.secrets.response.nested.PositionResponse;
import umonaz.omnibus.secrets.rdb.entity.Secrets;
import umonaz.omnibus.utils.HangulGenerator;

@RequiredArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public final class SecretsResponse {

    private final UUID id;

    private final String text;

    private final String type;

    private final List<AssetsResponse> assets;

    private final PositionResponse position;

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
                              .position(PositionResponse.of(secrets.getPosition()))
                              .createdAt(HangulGenerator.getHangulDate(secrets.getCreatedAt()))
                              .updateAt(HangulGenerator.getHangulDate(secrets.getUpdatedAt()))
                              .build();             
    }
}
