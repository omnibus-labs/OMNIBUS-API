package umonaz.omnibus.seed.common.constant.progress;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor( access =  AccessLevel.PACKAGE )
public enum ProgressBarColorCode {

    BLACK(30, "검정"),
    RED(31, "빨강"),
    GREEN(32, "초록"),
    YELLOW(33, "노랑"),
    BLUE(34, "파랑"),
    MAGENTA(35, "자홍"),
    CYAN(36, "청록"),
    WHITE(37, "흰색");

    private final Integer code;

    private final String description;
}
