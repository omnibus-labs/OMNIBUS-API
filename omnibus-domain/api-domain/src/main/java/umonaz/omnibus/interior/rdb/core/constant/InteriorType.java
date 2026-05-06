package umonaz.omnibus.interior.rdb.core.constant;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;

import lombok.Getter;
import umonaz.omnibus.interior.exception.InteriorInvalidTypeException;

@Getter
public enum InteriorType {

    WALL("wall", "벽"),
    FLOOR("floor", "바닥"),
    PROP("prop", "소품");

    private final String type;

    private final String description;

    InteriorType(final String type, final String description){
        this.type = type;
        this.description = description;
    }
    
    public static InteriorType of(final String type){
        return Stream.of(values())
                     .filter(interiorType -> interiorType.getType().equalsIgnoreCase(type))
                     .findAny()
                     .orElseThrow(InteriorInvalidTypeException::new);
    }

    @JsonCreator
    public static InteriorType execute(final String type){
        return InteriorType.of(type);
    }
}
