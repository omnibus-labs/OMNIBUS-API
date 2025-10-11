package com.omnibus.web.rest.relation.dto.nested;

import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;

@Getter
public final class RelationCurrentPaintResponse extends RelationCurrentDecorationResponse{

    private final String handleColorName;

    private final Double aspectRatio;

    @QueryProjection
    public RelationCurrentPaintResponse(final String id, final String imageUrl, final String handleColorName, final Double aspectRatio){
        super(id,imageUrl);
        this.handleColorName = handleColorName;
        this.aspectRatio = aspectRatio;
    }
}
