package com.omnibus.web.rest.relation.dto.response;

import java.util.List;

import org.springframework.data.domain.Page;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.web.rest.common.Pagination;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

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
