package com.omnibus.web.rest.door.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class DoorResponse {

    private final String userName;

    private final String userCode;

    private final String profileImageUrl;
    
}
