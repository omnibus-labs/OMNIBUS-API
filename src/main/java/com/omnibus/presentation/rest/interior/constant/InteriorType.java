package com.omnibus.presentation.rest.interior.constant;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.omnibus.infrastructure.exception.BadRequestException;

import lombok.Getter;

@Getter
public enum InteriorType {

    WALL("wall", "벽"),
    FLOOR("floor", "바닥"),
    PROP("prop", "소품");

    private final String type;

    private final String decription;

    InteriorType(final String type, final String description){
        this.type = type;
        this.decription = description;
    }
    
    public static InteriorType of(final String type){
        return Stream.of(values())
                     .filter(interiorType -> interiorType.getType().equalsIgnoreCase(type))
                     .findAny()
                     .orElseThrow(() -> new BadRequestException("해당 값은 지원하지 않습니다!"));
    }

    @JsonCreator
    public static InteriorType execute(final String type){
        return InteriorType.of(type);
    }
}
