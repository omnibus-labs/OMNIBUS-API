package umonaz.omnibus.postit.domain.projection;

public record PostItAttachPurchase(boolean granted, int paidCreditsRemaining) {

    public static PostItAttachPurchase granted(final int paidCreditsRemaining) {
        return new PostItAttachPurchase(true, paidCreditsRemaining);
    }

    public static PostItAttachPurchase alreadyGranted(final int paidCreditsRemaining) {
        return new PostItAttachPurchase(false, paidCreditsRemaining);
    }
}
