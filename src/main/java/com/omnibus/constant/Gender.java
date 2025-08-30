package com.omnibus.constant;

import java.util.stream.Stream;

import com.omnibus.constant.nested.GenderType;
import com.omnibus.exception.BadRequestException;

import lombok.Getter;

@Getter
public enum Gender {

    MALE(GenderType.M, "남자"),
    FEMALE(GenderType.F, "여자");

    private final GenderType genderType;
    private final String description;

    Gender(final GenderType genderType, final String description){
        this.genderType = genderType;
        this.description = description;
    }

    public static Gender of(final String type){
        return Stream.of(values())
                     .filter(gender -> gender.getGenderType().toString().equalsIgnoreCase(type))
                     .findAny()
                     .orElseThrow(() -> new BadRequestException("해당 값은 지원하지 않습니다!"));
    }
}
