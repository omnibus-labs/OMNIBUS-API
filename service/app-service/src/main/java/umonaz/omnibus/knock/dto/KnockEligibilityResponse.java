package umonaz.omnibus.knock.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.knock.projection.KnockEligibility;

@Getter
@RequiredArgsConstructor
@Builder
public final class KnockEligibilityResponse {

    @Schema(description = "오늘 이 사람에게 무료 노크를 보낼 수 있으면 true", example = "true")
    private final boolean canKnockFreeToday;

    @Schema(description = "문 중앙 노크 UI(오버레이)를 열어도 되면 true", example = "true")
    private final boolean canOpenOverlay;

    public static KnockEligibilityResponse of(final KnockEligibility eligibility) {
        return KnockEligibilityResponse.builder()
                .canKnockFreeToday(eligibility.canKnockFreeToday())
                .canOpenOverlay(eligibility.canOpenOverlay())
                .build();
    }
}
