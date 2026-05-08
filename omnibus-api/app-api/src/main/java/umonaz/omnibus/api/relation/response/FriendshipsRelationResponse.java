package umonaz.omnibus.api.relation.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;

@Getter
@RequiredArgsConstructor
@Builder
public final class FriendshipsRelationResponse {

    @JsonProperty("requests")
    private final List<RelationDetailReponse> relationDetailReponses;

    private final Pagination pagination;

    public static FriendshipsRelationResponse of(final Page<RelationDetailReponse> pageRelationDetailReponses) {
        return FriendshipsRelationResponse.builder()
                .relationDetailReponses(pageRelationDetailReponses.getContent())
                .pagination(Pagination.of(pageRelationDetailReponses))
                .build();
    }
}
