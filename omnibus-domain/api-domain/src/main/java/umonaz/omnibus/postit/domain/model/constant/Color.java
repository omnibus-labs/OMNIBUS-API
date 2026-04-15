package umonaz.omnibus.postit.domain.model.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.stream.Stream;

@RequiredArgsConstructor( access = AccessLevel.PACKAGE )
@Getter
public enum Color {

    PINK("pink", "분홍"),
    ORANGE("orange", "주황"),
    YELLOW("yellow", "노랑"),
    GREEN("green", "초록"),
    BLUE("blue", "파랑"),
    PURPLE("purple", "보라");

    private final String denote;
    private final String value;

    public static Color of( String value ) {
        return  Stream.of(values())
                      .filter(relationName -> relationName.getValue().equalsIgnoreCase(value))
                      .findAny()
                      .orElseThrow(() -> new UnsupportedOperationException("해당 값은 지원하지 않습니다!"));
    }

    @JsonCreator
    public static Color execute(final String value){
        return Color.of(value);
    }

}
