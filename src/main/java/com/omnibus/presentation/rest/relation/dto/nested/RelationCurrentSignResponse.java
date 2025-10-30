package com.omnibus.presentation.rest.relation.dto.nested;

import java.util.Objects;
import java.util.UUID;

import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door.current.QCurrentSign;
import com.omnibus.domain.door_decoration.QSign;
import com.omnibus.presentation.rest.relation.dto.nested.QRelationCurrentSignResponse;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;

import lombok.Getter;

@Getter
public final class RelationCurrentSignResponse extends RelationCurrentDecorationResponse{

    private final Double width;

    private final PositionResponse position;

    private final Double aspectRatio;
    
    @QueryProjection
    public RelationCurrentSignResponse(final UUID id, final String imageUrl, final Double width, final PositionResponse position, final Double aspectRatio){
        super(id,imageUrl);
        this.width = width;
        this.position = Objects.isNull(position)? null: position;
        this.aspectRatio = aspectRatio;
    }

    public static ConstructorExpression<RelationCurrentSignResponse> of(final QCurrentSign qCurrentSign){
        return new QRelationCurrentSignResponse(qCurrentSign.sign.id, qCurrentSign.sign.image.fullUrl, qCurrentSign.sign.width, PositionResponse.of(qCurrentSign.sign.position), qCurrentSign.sign.aspectRatio);
    }
}
