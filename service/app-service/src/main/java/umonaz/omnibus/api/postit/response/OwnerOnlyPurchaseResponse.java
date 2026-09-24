package umonaz.omnibus.api.postit.response;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyPurchase;

/**
 * 「문 주인에게만 공개」 유료 권한 구매 결과.
 *
 * @param granted 이번 요청으로 권한이 새로 적립되었으면 true. 같은 결제 식별자의 재시도면 false
 * @param remainingCredits 적립 후 남은 권한 횟수
 */
@Schema(description = "「문 주인에게만 공개」 유료 권한 구매 결과")
public record OwnerOnlyPurchaseResponse(
        @Schema(description = "이번 요청으로 권한이 새로 적립되었는지. 같은 결제 식별자의 재시도면 false", example = "true") boolean granted,
        @Schema(description = "적립 후 남은 권한 횟수", example = "1") int remainingCredits) {

    public static OwnerOnlyPurchaseResponse of(final OwnerOnlyPurchase purchase) {
        return new OwnerOnlyPurchaseResponse(purchase.granted(), purchase.remainingCredits());
    }
}
