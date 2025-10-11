package com.omnibus.web.rest.relation.dto.response;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.relation.constant.RelationName;
import com.omnibus.web.rest.relation.dto.nested.RelationUserReponse;
import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;
@Getter
public final class RelationDetailReponse {

    private final String relationId;

    @JsonProperty("relation")
    private final RelationName relationName;

    @JsonProperty("user")
    private final RelationUserReponse relationUserReponse;
    
    @JsonProperty("doorPreview")
    private final RelationDecorationResponse relationDecorationResponse;

    @QueryProjection
    public RelationDetailReponse(final String relationId,final RelationName relationName ,final RelationUserReponse relationUserReponse, final RelationDecorationResponse relationDecorationResponse){
        this.relationId = relationId;
        this.relationName = relationName;
        this.relationUserReponse = relationUserReponse;
        this.relationDecorationResponse = Objects.isNull(relationDecorationResponse)? null : relationDecorationResponse;
    }

}
