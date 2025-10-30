package com.omnibus.presentation.rest.relation.dto.response;

import java.util.List;
import org.springframework.data.domain.Page;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.presentation.rest.common.Pagination;
import com.omnibus.presentation.rest.relation.dto.nested.RelationRequestReponse;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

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
