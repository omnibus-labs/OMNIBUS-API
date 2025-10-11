package com.omnibus.web.rest.relation.dto.nested;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.web.rest.door_decoration.dto.response.nested.PositionResponse;

import lombok.Getter;

@Getter
public final class RelationCurrentHandleResponse extends RelationCurrentDecorationResponse{

    @JsonProperty("position")
    private final PositionResponse positionResponse;

    private final Map<String, Double> size;

    public RelationCurrentHandleResponse(final String id, final String imageUrl, final PositionResponse positionResponse,  final Map<String, Double> size){
        super(id,imageUrl);
        this.positionResponse = positionResponse;
        this.size = size;
    }
}
