package com.omnibus.presentation.rest.relation.dto.response;

import static com.omnibus.domain.relation.QRelation.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.relation.Relation;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class RelationResponse {

    @JsonProperty("id")
    private final String relationId;

    private final String requesterId;

    private final String targetId;

    private final String relationName;

    private final String status;

    private final String requestedAt;

    public static RelationResponse of(final Relation relation){
        return RelationResponse.builder()
                               .relationId(relation.getId().toString())
                               .requesterId(relation.getUser().getId().toString())
                               .targetId(relation.getRelationUser().getId().toString())
                               .relationName(relation.getRelationName().getDescription())
                               .status(relation.getStatus().getDescription())
                               .requestedAt(relation.getCreatedAt().toString())
                               .build();
    }
}
