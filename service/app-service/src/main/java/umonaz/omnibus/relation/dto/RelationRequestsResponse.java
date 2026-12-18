package umonaz.omnibus.relation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;

@Getter
@RequiredArgsConstructor
@Builder
public final class RelationRequestsResponse {

    @JsonProperty("requests")
    private final List<RelationRequesterReponse> relationReponses;

    private final Pagination pagination;

    public static RelationRequestsResponse of(
            final Page<RelationRequesterReponse> pageRelationResponses, final long unreadCount) {
        return RelationRequestsResponse.builder()
                .relationReponses(pageRelationResponses.getContent())
                .pagination(Pagination.of(pageRelationResponses, unreadCount))
                .build();
    }
}
