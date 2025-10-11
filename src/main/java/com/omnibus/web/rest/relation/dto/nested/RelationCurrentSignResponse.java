package com.omnibus.web.rest.relation.dto.nested;

import com.omnibus.web.rest.door_decoration.dto.response.nested.PositionResponse;
import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;

@Getter
public final class RelationCurrentSignResponse extends RelationCurrentDecorationResponse{

    private final Double width;

    private final PositionResponse position;

    private final Double aspectRatio;
    
    @QueryProjection
    public RelationCurrentSignResponse(final String id, final String imageUrl, final Double width, final PositionResponse position, final Double aspectRatio){
        super(id,imageUrl);
        this.width = width;
        this.position = position;
        this.aspectRatio = aspectRatio;
    }
}
