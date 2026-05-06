package umonaz.omnibus.decoration.domain.command.constant;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
//import com.omnibus.infrastructure.exception.BadRequestException;

import lombok.Getter;
import umonaz.omnibus.decoration.exception.DoorDecorationInvalidTypeException;

@Getter
public enum DoorDecorationType {

    PAINT("paint", "페인트"),
    HANDLE("handle", "손잡이"),
    SIGN("sign","표지판");
    
    private final String type;
    private final String description;

    DoorDecorationType(final String type, final String descritpion){
        this.type = type;
        this.description = descritpion;
    }

    public static DoorDecorationType of(final String type){
        return Stream.of(values())
                     .filter(doorDecorationType -> doorDecorationType.getType().equalsIgnoreCase(type))
                     .findAny()
                     .orElseThrow(DoorDecorationInvalidTypeException::new);
    }

    @JsonCreator
    public static DoorDecorationType execute(final String type){
        return DoorDecorationType.of(type);
    }
}
