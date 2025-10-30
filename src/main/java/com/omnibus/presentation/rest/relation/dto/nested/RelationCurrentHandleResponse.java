package com.omnibus.presentation.rest.relation.dto.nested;

import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door_decoration.QHandle;
import com.omnibus.presentation.rest.relation.dto.nested.QRelationCurrentHandleResponse;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;

import lombok.Getter;

@Getter
public final class RelationCurrentHandleResponse extends RelationCurrentDecorationResponse{

    @JsonProperty("position")
    private final PositionResponse positionResponse;

    private final Map<String, Double> size;

    @QueryProjection
    public RelationCurrentHandleResponse(final UUID id, final String imageUrl, final PositionResponse positionResponse,  final Map<String, Double> size){
        super(id,imageUrl);
        this.positionResponse = positionResponse;
        this.size = size;
    }

    public static ConstructorExpression<RelationCurrentHandleResponse> of(QHandle qhandle){
        return new QRelationCurrentHandleResponse(qhandle.id, qhandle.image.fullUrl, PositionResponse.of(qhandle.position), qhandle.size);
    }
}
