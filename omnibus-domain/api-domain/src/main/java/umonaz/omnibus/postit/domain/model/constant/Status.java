package umonaz.omnibus.postit.domain.model.constant;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.exception.PostItInvalidRequestException;

import java.util.stream.Stream;

@RequiredArgsConstructor( access = AccessLevel.PACKAGE )
@Getter
public enum Status {

    ARCHIVED("보관된 상태", "archived"),
    ACTIVE("활성화 상태", "active");

    private final String denote;
    private final String type;

    public static Status of( String type ) {
        return Stream.of(values())
                     .filter(status -> status.getType().equalsIgnoreCase(type))
                     .findAny()
                     .orElseThrow(PostItInvalidRequestException::new);
    }

}
