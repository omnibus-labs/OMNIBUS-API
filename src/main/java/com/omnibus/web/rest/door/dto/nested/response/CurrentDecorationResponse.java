package com.omnibus.web.rest.door.dto.nested.response;

import java.util.Map;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public abstract class CurrentDecorationResponse {

    private String id;

    private String imageUrl;

    private Map<String, Object> settings;
    
}
