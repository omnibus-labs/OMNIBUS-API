package umonaz.omnibus.door.domain.model.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.stream.Stream;
import umonaz.omnibus.door.exception.NotSupportedEraserSourceException;

public enum EraserSource {
    FREE,

    REWARDED;

    @JsonCreator
    public static EraserSource of(final String value) {
        return Stream.of(values())
                .filter(source -> source.name().equalsIgnoreCase(value))
                .findAny()
                .orElseThrow(NotSupportedEraserSourceException::new);
    }
}
