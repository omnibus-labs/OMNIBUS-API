package umonaz.omnibus.door.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.door.domain.model.constant.EraserSource;

public record EraserUseRequest(
        @Schema(
                        description = "차감할 지우개 종류. free = 무료 잔량에서 차감, rewarded = 보상형 광고 시청 1회를 소비(무료 잔량은 그대로)",
                        example = "free",
                        allowableValues = {"free", "rewarded"},
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotNull(message = "지우개 종류(source)는 필수입니다")
                EraserSource source) {}
