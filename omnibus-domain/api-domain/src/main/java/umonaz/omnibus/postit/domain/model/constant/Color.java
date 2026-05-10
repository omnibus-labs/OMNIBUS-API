package umonaz.omnibus.postit.domain.model.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.exception.PostItInvalidRequestException;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public enum Color {
    PINK("분홍", "pink"),
    ORANGE("주황", "orange"),
    YELLOW("노랑", "yellow"),
    GREEN("초록", "green"),
    BLUE("파랑", "blue"),
    PURPLE("보라", "purple"),
    ;

    private final String denote;
    private final String value;

    public static Color of(String value) {
        return Stream.of(values())
                .filter(color -> color.getValue().equalsIgnoreCase(value))
                .findAny()
                .orElseThrow(PostItInvalidRequestException::new);
    }

    @JsonCreator
    public static Color execute(final String value) {
        return Color.of(value);
    }
}
