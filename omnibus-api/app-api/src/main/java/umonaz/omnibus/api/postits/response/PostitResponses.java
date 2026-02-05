package umonaz.omnibus.api.postits.response;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postits.domain.model.entity.Postit;

@Getter
@Builder
@RequiredArgsConstructor
public final class PostitResponses {

    @JsonProperty( value = "active" )
    @Builder.Default
    private final List<ActivePostitResponse> activePostits = new ArrayList<ActivePostitResponse>();

    @JsonProperty( value = "archived" )
    @Builder.Default
    private final List<ArchivedPostitResponse> archivedPostits = new ArrayList<ArchivedPostitResponse>();

    public static PostitResponses of( final List<Postit> postits ){
        return PostitResponses.builder()
                              .activePostits( postits.stream().map(postit -> ActivePostitResponse.of(postit)).toList() )
                              .build();
    }
    
}
