package com.omnibus.web.rest.relation.dto.nested;

import java.util.Objects;

import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;

@Getter
public final class RelationUserReponse {

    private final String userId;

    private final String name;

    private final String userCode;

    private final String profileImageUrl;


    @QueryProjection
    public RelationUserReponse(final String userId, final String name, final String userCode, final String profileImageUrl){
        this.userId = userId;
        this.name = name;
        this.userCode = userCode;
        this.profileImageUrl = Objects.isNull(profileImageUrl)? null: profileImageUrl;
    }
}
