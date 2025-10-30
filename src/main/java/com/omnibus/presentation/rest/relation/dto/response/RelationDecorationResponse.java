package com.omnibus.presentation.rest.relation.dto.response;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door.QDoor;
import com.omnibus.domain.door.current.QCurrentDoorDecoration;
import com.omnibus.domain.door.current.QCurrentSign;
import com.omnibus.presentation.rest.relation.dto.nested.RelationCurrentHandleResponse;
import com.omnibus.presentation.rest.relation.dto.nested.RelationCurrentPaintResponse;
import com.omnibus.presentation.rest.relation.dto.nested.RelationCurrentSignResponse;
import com.omnibus.presentation.rest.relation.dto.response.QRelationDecorationResponse;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.group.GroupBy;
import com.querydsl.core.types.ConstructorExpression;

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
        this.relationCurrentHandleResponse = relationCurrentHandleResponse.isNull()? null: relationCurrentHandleResponse;
        this.relationCurrentPaintResponse = relationCurrentPaintResponse.isNull()? null: relationCurrentPaintResponse;
        this.relationCurrentSignResponses = 
            Objects.isNull(relationCurrentSignResponses) || (!relationCurrentSignResponses.isEmpty()) && relationCurrentSignResponses.get(0).isNull()? 
            Collections.emptyList() : relationCurrentSignResponses;
    }

    public static ConstructorExpression<RelationDecorationResponse> of(final QCurrentDoorDecoration qCurrentDoorDecoration, final QCurrentSign qCurrentSign){
        return new QRelationDecorationResponse(RelationCurrentPaintResponse.of(qCurrentDoorDecoration.paint), RelationCurrentHandleResponse.of(qCurrentDoorDecoration.handle), GroupBy.list(RelationCurrentSignResponse.of(qCurrentSign)));
    }
    
}
