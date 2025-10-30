package com.omnibus.presentation.rest.relation.dto.nested;

import java.util.Objects;
import java.util.UUID;
import com.omnibus.domain.door_decoration.QPaint;
import com.omnibus.presentation.rest.relation.dto.nested.QRelationCurrentPaintResponse;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;

import lombok.Getter;

@Getter
public final class RelationCurrentPaintResponse extends RelationCurrentDecorationResponse{

    private final String handleColorName;

    private final Double aspectRatio;

    @QueryProjection
    public RelationCurrentPaintResponse(final UUID id, final String imageUrl, final String handleColorName, final Double aspectRatio){
        super(id,imageUrl);
        this.handleColorName = handleColorName;
        this.aspectRatio = aspectRatio;
    }
   
    public static ConstructorExpression<RelationCurrentPaintResponse> of(QPaint qPaint){
        return new QRelationCurrentPaintResponse(qPaint.id, qPaint.image.fullUrl, qPaint.handleColorName, qPaint.paintAspectRatio);
    }
}
