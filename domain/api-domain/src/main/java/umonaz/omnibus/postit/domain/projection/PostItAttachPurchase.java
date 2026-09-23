package umonaz.omnibus.postit.domain.projection;

/**
 * 「추가 작성 1회」 크레딧 구매 결과.
 *
 * @param granted 이번 요청으로 크레딧이 새로 적립되었으면 true. 같은 결제 식별자의 재시도면 false
 * @param paidCreditsRemaining 적립 후 이 문에 남은 유료 크레딧 수
 */
public record PostItAttachPurchase(boolean granted, int paidCreditsRemaining) {

    public static PostItAttachPurchase granted(final int paidCreditsRemaining) {
        return new PostItAttachPurchase(true, paidCreditsRemaining);
    }

    /** 같은 결제 식별자로 이미 적립한 뒤의 재시도. 잔여만 다시 알려 준다. */
    public static PostItAttachPurchase alreadyGranted(final int paidCreditsRemaining) {
        return new PostItAttachPurchase(false, paidCreditsRemaining);
    }
}
