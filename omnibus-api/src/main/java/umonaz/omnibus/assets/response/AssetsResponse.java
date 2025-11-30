package umonaz.omnibus.assets.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.assets.rdb.entity.Assets;

@Getter
@RequiredArgsConstructor
@Builder
public final class AssetsResponse {

    private final String id;

    private final String contentType;
    
    private final String url;

    public static AssetsResponse of(final Assets assets){
        return AssetsResponse.builder()
                             .id(assets.getId().toString())
                             .contentType(assets.getContentType())
                             .url(assets.getFullUrl())
                             .build();
    }

}
