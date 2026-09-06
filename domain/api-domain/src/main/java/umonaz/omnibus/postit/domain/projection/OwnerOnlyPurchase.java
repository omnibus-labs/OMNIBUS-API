package umonaz.omnibus.postit.domain.projection;

/**
 * 「문 주인에게만 공개」 권한 구매 결과.
 *
 * @param granted 이번 요청으로 권한이 새로 적립되었으면 true. 같은 결제 식별자의 재시도면 false
 * @param remainingCredits 적립 후 남은 유료 권한 횟수
 */
public record OwnerOnlyPurchase(boolean granted, int remainingCredits) {

    public static OwnerOnlyPurchase granted(final int remainingCredits) {
        return new OwnerOnlyPurchase(true, remainingCredits);
    }

    /** 같은 결제 식별자로 이미 적립한 뒤의 재시도. 잔여만 다시 알려 준다. */
    public static OwnerOnlyPurchase alreadyGranted(final int remainingCredits) {
        return new OwnerOnlyPurchase(false, remainingCredits);
    }
}
