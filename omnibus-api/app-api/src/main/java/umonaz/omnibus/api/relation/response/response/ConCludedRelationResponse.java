package umonaz.omnibus.api.relation.response.response;

import java.util.List;

import org.springframework.data.domain.Page;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;

@Getter
@RequiredArgsConstructor
@Builder
public final class ConCludedRelationResponse {

    @JsonProperty("requests")
    private final List<RelationDetailReponse> relationDetailReponses;

    private final Pagination pagination;
    
    public static ConCludedRelationResponse of(final Page<RelationDetailReponse> pageRelationDetailReponses){
        return ConCludedRelationResponse.builder()
                               .relationDetailReponses(pageRelationDetailReponses.getContent())
                               .pagination(Pagination.of(pageRelationDetailReponses))
                               .build();
    }
}
