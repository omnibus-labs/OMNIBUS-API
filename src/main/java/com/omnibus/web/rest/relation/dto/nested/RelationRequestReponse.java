package com.omnibus.web.rest.relation.dto.nested;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;

@Getter
public final class RelationRequestReponse {

    private final String requestId;

    @JsonProperty("requester")
    private final RequesterResponse requesterResponse;

    private final String createdAt;

    @QueryProjection
    public RelationRequestReponse(final String requestId, final RequesterResponse requesterResponse, final String createAt){
        this.requestId = requestId;
        this.requesterResponse = requesterResponse;
        this.createdAt = createAt;
    }
}
