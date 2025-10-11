package com.omnibus.web.rest.relation.dto.response;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.web.rest.relation.dto.nested.RelationCurrentHandleResponse;
import com.omnibus.web.rest.relation.dto.nested.RelationCurrentPaintResponse;
import com.omnibus.web.rest.relation.dto.nested.RelationCurrentSignResponse;
import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;

@Getter

public final class RelationDecorationResponse {

    @JsonProperty("currentPaint")
    private final RelationCurrentPaintResponse relationCurrentPaintResponse;

    @JsonProperty("currentHandle")
    private final RelationCurrentHandleResponse relationCurrentHandleResponse;

    @JsonProperty("signs")
    private final List<RelationCurrentSignResponse> relationCurrentSignResponses;

    @QueryProjection
    public RelationDecorationResponse(final RelationCurrentPaintResponse relationCurrentPaintResponse,final RelationCurrentHandleResponse relationCurrentHandleResponse,final List<RelationCurrentSignResponse> relationCurrentSignResponses ){
        this.relationCurrentHandleResponse = relationCurrentHandleResponse;
        this.relationCurrentPaintResponse = relationCurrentPaintResponse;
        this.relationCurrentSignResponses = Objects.isNull(relationCurrentSignResponses)? Collections.emptyList() : relationCurrentSignResponses;
    }
}
