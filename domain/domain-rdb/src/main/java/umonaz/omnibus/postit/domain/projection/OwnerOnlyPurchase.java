package umonaz.omnibus.postit.domain.projection;

public record OwnerOnlyPurchase(boolean granted, int remainingCredits) {

    public static OwnerOnlyPurchase granted(final int remainingCredits) {
        return new OwnerOnlyPurchase(true, remainingCredits);
    }

    public static OwnerOnlyPurchase alreadyGranted(final int remainingCredits) {
        return new OwnerOnlyPurchase(false, remainingCredits);
    }
}
