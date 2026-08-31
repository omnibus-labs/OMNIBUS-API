package umonaz.omnibus.api.door.request.door;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.door.domain.model.constant.EraserSource;

/**
 * 지우개 1회 사용 요청.
 *
 * <p>{@code source} 는 어떤 재원에서 깎을지를 가른다. 지금은 {@code free} 만 받고, 그 밖의 값은 {@link EraserSource} 가
 * DOOR-005 로 거절한다.
 */
public record EraserUseRequest(
        @Schema(
                        description = "차감할 지우개 종류 (현재 free 만 지원)",
                        example = "free",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotNull(message = "지우개 종류(source)는 필수입니다")
                EraserSource source) {}
