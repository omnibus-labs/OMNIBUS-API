package umonaz.omnibus.interior.rdb.core.constant;

import java.util.stream.Stream;

// import com.omnibus.infrastructure.exception.BadRequestException;

import lombok.Getter;
import umonaz.omnibus.interior.exception.InteriorInvalidTypeException;

@Getter
public enum FloorType {

    NONE("none", "none"),
    CHECK("check", "check"),
    STRIPE("stripe", "stripe");

    private final String type;
    private final String description;

    FloorType(final String type, final String description){
        this.type = type;
        this.description = description;
    }

    public static FloorType of(String type){
        return Stream.of(values())
                     .filter(floorType -> floorType.getType().equalsIgnoreCase(type))
                     .findAny()
                     .orElseThrow(InteriorInvalidTypeException::new);
    }

}
