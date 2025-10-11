package com.omnibus.web.rest.relation.dto.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.web.rest.common.Pagination;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class RelationResponse {

    @JsonProperty("requests")
    private final List<RelationDetailReponse> relationDetailReponses;

    private final Pagination pagination;
    
}
