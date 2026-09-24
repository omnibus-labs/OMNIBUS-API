package umonaz.omnibus.api.knock.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.knock.projection.KnockEligibility;

/**
 * 노크 가능 여부 응답.
 *
 * <p>「추가 노크 1회」가 오버레이 노출과 노크 전송을 한 결제로 묶은 단일 상품이라 지금은 두 값이 항상 같다. 상품이 쪼개지면 서버에서만 갈라지도록 필드를
 * 따로 둔다.
 */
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
