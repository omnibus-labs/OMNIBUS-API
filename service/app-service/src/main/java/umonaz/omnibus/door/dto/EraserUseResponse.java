package umonaz.omnibus.door.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record EraserUseResponse(@Schema(description = "차감 후 남은 무료 지우개 횟수", example = "2") Integer eraserCount) {

    public static EraserUseResponse of(final Integer eraserCount) {
        return new EraserUseResponse(eraserCount);
    }
}
