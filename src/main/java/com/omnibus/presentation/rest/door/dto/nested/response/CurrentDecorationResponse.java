package com.omnibus.presentation.rest.door.dto.nested.response;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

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

    @JsonAnyGetter
    private Map<String, Object> settings;
    
}
