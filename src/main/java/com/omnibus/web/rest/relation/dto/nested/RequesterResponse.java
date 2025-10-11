package com.omnibus.web.rest.relation.dto.nested;

import com.querydsl.core.annotations.QueryProjection;

import lombok.Getter;

@Getter
public final class RequesterResponse {

    private final String userId;

    private final String name;

    private final String userCode;

    private final String profileImageUrl;

    @QueryProjection
    public RequesterResponse(final String userId, final String name, final String userCode, final String profileImageUrl){
        this.userId = userId;
        this.name = name;
        this.userCode = userCode;
        this.profileImageUrl = profileImageUrl;
    }
}
