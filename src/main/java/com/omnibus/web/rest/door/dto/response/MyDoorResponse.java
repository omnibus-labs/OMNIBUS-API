package com.omnibus.web.rest.door.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Builder
@Getter
@RequiredArgsConstructor
public final class MyDoorResponse {
    private final String userName;

    private final String userCode;

    private final String profileImageUrl;

    private final Boolean isInyeon;
    
}
