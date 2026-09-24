package umonaz.omnibus.api.door.request.door;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.door.domain.model.constant.EraserSource;

/**
 * 지우개 1회 사용 요청.
 *
 * <p>{@code source} 는 어떤 재원에서 깎을지를 가른다. {@code free} 는 계정에 지급된 무료 잔량에서, {@code rewarded} 는 보상형 광고를
 * 본 사실 하나에서 가져온다. 그 밖의 값은 {@link EraserSource} 가 DOOR-005 로 거절한다.
 */
public record EraserUseRequest(
        @Schema(
                        description = "차감할 지우개 종류. free = 무료 잔량에서 차감, rewarded = 보상형 광고 시청 1회를 소비(무료 잔량은 그대로)",
                        example = "free",
                        allowableValues = {"free", "rewarded"},
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotNull(message = "지우개 종류(source)는 필수입니다")
                EraserSource source) {}
