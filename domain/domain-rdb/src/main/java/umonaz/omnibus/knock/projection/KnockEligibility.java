package umonaz.omnibus.knock.projection;

public record KnockEligibility(boolean canKnockFreeToday, boolean canOpenOverlay) {

    public static KnockEligibility of(final boolean freeKnockAvailable) {
        return new KnockEligibility(freeKnockAvailable, freeKnockAvailable);
    }
}
