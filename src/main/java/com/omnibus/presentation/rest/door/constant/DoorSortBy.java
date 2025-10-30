package com.omnibus.presentation.rest.door.constant;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.omnibus.infrastructure.exception.BadRequestException;

import lombok.Getter;

@Getter
public enum DoorSortBy {

    LASTED("lasted", "최신순 (최근 활동 사용자 우선)"),
    RANDOM("random", "무작위 순서");

    private final String value;
    private final String description;

    DoorSortBy(String value, String description) {
        this.value = value;
        this.description = description;
    }

    @JsonCreator
    public static DoorSortBy of(String value){
        return Stream.of(values())
                     .filter(doorSortBy -> doorSortBy.getValue().equalsIgnoreCase(value))
                     .findAny()
                     .orElseThrow(() -> new BadRequestException("올바른 정렬 방식이 아닙니다."));   
    }

}
