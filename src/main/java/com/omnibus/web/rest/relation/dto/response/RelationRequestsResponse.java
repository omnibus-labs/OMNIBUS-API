package com.omnibus.web.rest.relation.dto.response;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.web.rest.common.Pagination;
import com.omnibus.web.rest.relation.dto.nested.RelationRequestReponse;
import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;

@Getter
public final class RelationRequestsResponse {

    @JsonProperty("requests")
    private final List<RelationRequestReponse> relationReponses;

    private final Pagination pagination;

    @QueryProjection
    public RelationRequestsResponse(final List<RelationRequestReponse> relationReponses, final Pagination pagination){
        this.relationReponses = relationReponses;
        this.pagination = pagination;
    }
}
