package com.omnibus.web.rest.relation.dto.nested;

import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;

@Getter
public abstract class RelationCurrentDecorationResponse{

    private final String id;

    private final String imageUrl;

    @QueryProjection
    public RelationCurrentDecorationResponse(final String id, final String imageUrl){
        this.id = id;
        this.imageUrl = imageUrl;
    }
}
