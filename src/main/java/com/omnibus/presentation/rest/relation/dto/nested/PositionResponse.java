package com.omnibus.presentation.rest.relation.dto.nested;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door_decoration.vo.QPosition;
import com.omnibus.presentation.rest.relation.dto.nested.QPositionResponse;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.dsl.Expressions;

import lombok.Getter;

@Getter
public final class PositionResponse {

    @JsonProperty("x")
    private final Double dx;

    @JsonProperty("y")
    private final Double dy;

    @QueryProjection
    public PositionResponse(final Double dx, final Double dy){
        this.dx = dx;
        this.dy = dy;
    }

    public static Expression<PositionResponse> of(QPosition qPosition){
        if(Objects.isNull(qPosition)){
            return Expressions.nullExpression(PositionResponse.class);
        }
        return new QPositionResponse(qPosition.dx, qPosition.dy);
    }
}