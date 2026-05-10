package umonaz.omnibus.users.domain.model.constant;

import java.util.stream.Stream;
import lombok.Getter;
import umonaz.omnibus.users.exception.UserNotSupportedTypeException;

@Getter
public enum Gender {
    MALE(GenderType.M, 1, "남자"),
    FEMALE(GenderType.F, 0, "여자");

    private final GenderType genderType;
    private final Integer number;
    private final String description;

    Gender(final GenderType genderType, final Integer number, final String description) {
        this.genderType = genderType;
        this.number = number;
        this.description = description;
    }

    public static Gender of(final String type) {
        return Stream.of(values())
                .filter(gender -> gender.getGenderType().toString().equalsIgnoreCase(type)
                        || gender.getNumber().toString().equalsIgnoreCase(type))
                .findAny()
                .orElseThrow(UserNotSupportedTypeException::new);
    }
}
