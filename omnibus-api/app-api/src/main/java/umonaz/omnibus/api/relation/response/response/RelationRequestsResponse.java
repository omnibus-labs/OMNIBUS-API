package umonaz.omnibus.api.relation.response.response;

import java.util.List;
import org.springframework.data.domain.Page;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequestReponse;

@Getter
@RequiredArgsConstructor
@Builder
public final class RelationRequestsResponse {

    @JsonProperty("requests")
    private final List<RelationRequestReponse> relationReponses;

    private final Pagination pagination;

    public static RelationRequestsResponse of(Page<RelationRequestReponse> pageRelationResponses){
        return RelationRequestsResponse.builder()
                                       .relationReponses(pageRelationResponses.getContent())
                                       .pagination(Pagination.of(pageRelationResponses))
                                       .build();
    }
}
