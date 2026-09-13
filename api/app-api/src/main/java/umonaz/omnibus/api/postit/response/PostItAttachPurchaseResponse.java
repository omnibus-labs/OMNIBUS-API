package umonaz.omnibus.api.postit.response;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.postit.domain.projection.PostItAttachPurchase;

/**
 * 포스트잇 「추가 작성 1회」 크레딧 구매 결과.
 *
 * @param granted 이번 요청으로 크레딧이 새로 적립되었으면 true. 같은 결제 식별자의 재시도면 false
 * @param paidCreditsRemaining 적립 후 이 문에 남은 유료 크레딧 수
 */
@Schema(description = "포스트잇 「추가 작성 1회」 크레딧 구매 결과")
public record PostItAttachPurchaseResponse(
        @Schema(description = "이번 요청으로 크레딧이 새로 적립되었는지. 같은 결제 식별자의 재시도면 false", example = "true") boolean granted,
        @Schema(description = "적립 후 이 문에 남은 유료 크레딧 수", example = "1") int paidCreditsRemaining) {

    public static PostItAttachPurchaseResponse of(final PostItAttachPurchase purchase) {
        return new PostItAttachPurchaseResponse(purchase.granted(), purchase.paidCreditsRemaining());
    }
}
