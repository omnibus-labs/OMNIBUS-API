package umonaz.omnibus.door.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.door.domain.model.Door;

public record EraserPolicyResponse(
        @Schema(description = "계정당 무료 지급 횟수", example = "3") int freeAllowance,
        @Schema(description = "무료 지급 재충전 주기", example = "none") String resetPeriod) {

    private static final String RESET_PERIOD_NONE = "none";

    public static EraserPolicyResponse ofFree() {
        return new EraserPolicyResponse(Door.FREE_ERASER_ALLOWANCE, RESET_PERIOD_NONE);
    }
}
