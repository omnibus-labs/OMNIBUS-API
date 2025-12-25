package umonaz.omnibus.api.assets.response;

import org.springframework.beans.factory.annotation.Value;

import lombok.Builder;
import lombok.Getter;
import umonaz.omnibus.asset.domain.model.Asset;

@Getter
public final class AssetsResponse {

    private final String id;

    private final String contentType;
    
    private final String fullURI;

    @Builder
    public AssetsResponse( final String id, final String contentType, final String fullURI ) {
        this.id = id;
        this.contentType = contentType;
        this.fullURI = fullURI;
    }


    public static AssetsResponse of(final Asset assets){
        return AssetsResponse.builder()
                             .id(assets.getId().toString())
                             .contentType(assets.getContentType())
                             .fullURI(assets.getFullURI())
                             .build();
    }

}
