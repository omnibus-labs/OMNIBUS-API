package umonaz.omnibus.api.ad.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;

@RequiredArgsConstructor
@Getter
@Builder
@Schema(description = "문 영역 기준 전단지 좌상단 모서리의 상대 좌표 (0.0~1.0, 좌상단 원점)")
public final class AdPositionResponse {

    @Schema(description = "가로 좌표", example = "0.35")
    private final Double dx;

    @Schema(description = "세로 좌표", example = "0.42")
    private final Double dy;

    public static AdPositionResponse of(final AdPosition position) {
        if (Objects.isNull(position)) {
            return null;
        }
        return AdPositionResponse.builder()
                .dx(position.getDx())
                .dy(position.getDy())
                .build();
    }
}
