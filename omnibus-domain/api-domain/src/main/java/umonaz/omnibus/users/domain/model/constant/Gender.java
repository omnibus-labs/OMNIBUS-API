package umonaz.omnibus.users.domain.model.constant;

import java.util.stream.Stream;

import lombok.Getter;
import umonaz.omnibus.users.exception.UserNotSupportedTypeException;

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
                     .orElseThrow(UserNotSupportedTypeException::new);
    }
}
