package umonaz.omnibus.door.domain.model.constant;

import java.util.stream.Stream;
import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import umonaz.omnibus.door.exception.DoorInvalidSortTypeException;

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
                     .orElseThrow(DoorInvalidSortTypeException::new);
    }

}
