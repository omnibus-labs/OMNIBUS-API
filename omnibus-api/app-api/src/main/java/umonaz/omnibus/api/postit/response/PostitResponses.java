package umonaz.omnibus.api.postit.response;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.Postit;

@Getter
@Builder
@RequiredArgsConstructor
public final class PostitResponses {

    @JsonProperty( value = "active" )
    private final List<ActivePostitResponse> activePostits;

    @JsonProperty( value = "archived" )
    private final List<ArchivedPostitResponse> archivedPostits;

    public static PostitResponses of( final List<Postit> postits ){
        final List<ActivePostitResponse> activePostits = new ArrayList<ActivePostitResponse>();
        final List<ArchivedPostitResponse> archivedPostits = new ArrayList<ArchivedPostitResponse>();

        postits.forEach( postit -> {
            switch ( postit.getStatus() ){
                case ACTIVE -> {
                    activePostits.add( ActivePostitResponse.of(postit) );
                }
                case ARCHIVED -> {
                    archivedPostits.add( ArchivedPostitResponse.of(postit) );
                }
                default -> {}
            }
        });

        return PostitResponses.builder()
                              .activePostits( activePostits )
                              .archivedPostits( archivedPostits )
                              .build();
    }
    
}
