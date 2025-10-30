package com.omnibus.presentation.rest.relation.dto.nested;

import java.util.Objects;
import java.util.UUID;
import com.omnibus.domain.users.QUsers;
import com.omnibus.presentation.rest.relation.dto.nested.QRelationUserReponse;
import com.querydsl.core.annotations.QueryProjection;
import com.querydsl.core.types.ConstructorExpression;

import lombok.Getter;

@Getter
public final class RelationUserReponse {

    private final String userId;

    private final String name;

    private final String userCode;

    private final String profileImageUrl;

    @QueryProjection
    public RelationUserReponse(final UUID userId, final String name, final String userCode, final String profileImageUrl){
        this.userId = userId.toString();
        this.name = name;
        this.userCode = userCode;
        this.profileImageUrl = Objects.isNull(profileImageUrl)? null: profileImageUrl;
    }

    public static ConstructorExpression<RelationUserReponse> of(QUsers users){
        return new QRelationUserReponse(users.id, users.name, users.userCode, users.asset.fullUrl);
    }
}
