package com.omnibus.presentation.rest.relation.dto.response;

import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door.current.QCurrentDoorDecoration;
import com.omnibus.domain.door.current.QCurrentSign;
import com.omnibus.domain.relation.QRelation;
import com.omnibus.domain.relation.constant.RelationName;
import com.omnibus.domain.users.QUsers;
import com.omnibus.presentation.rest.relation.dto.nested.RelationUserReponse;
import com.omnibus.presentation.rest.relation.dto.response.QRelationDetailReponse;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;

import lombok.Getter;
@Getter
public final class RelationDetailReponse {

    private final String relationId;

    @JsonProperty("relation")
    private final String relationName;

    @JsonProperty("user")
    private final RelationUserReponse relationUserReponse;
    
    @JsonProperty("doorPreview")
    private final RelationDecorationResponse relationDecorationResponse;

    @QueryProjection
    public RelationDetailReponse(final UUID relationId,final RelationName relationName ,final RelationUserReponse relationUserReponse, final RelationDecorationResponse relationDecorationResponse){
        this.relationId = relationId.toString();
        this.relationName = relationName.getDescription();
        this.relationUserReponse = relationUserReponse;
        this.relationDecorationResponse = relationDecorationResponse;
    }

    public static ConstructorExpression<RelationDetailReponse> of(final QRelation qRelation, final QUsers user, QCurrentDoorDecoration qCurrentDoorDecoration,final QCurrentSign qCurrentSign){
        return new QRelationDetailReponse(qRelation.id, qRelation.relationName, RelationUserReponse.of(user), RelationDecorationResponse.of(qCurrentDoorDecoration, qCurrentSign));
    }

}
