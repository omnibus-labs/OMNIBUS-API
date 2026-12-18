package umonaz.omnibus.postit.domain.projection;

public record PostItAttachEligibility(
        boolean canAttach, boolean inyeon, int freeRemainingToday, int paidCreditsRemaining) {

    public static PostItAttachEligibility of(
            final boolean inyeon, final boolean freeAvailableToday, final int paidCreditsRemaining) {
        return new PostItAttachEligibility(
                inyeon || freeAvailableToday || paidCreditsRemaining > 0,
                inyeon,
                freeAvailableToday ? 1 : 0,
                paidCreditsRemaining);
    }

    public static PostItAttachEligibility unrestricted(
            final boolean inyeon, final boolean freeAvailableToday, final int paidCreditsRemaining) {
        return new PostItAttachEligibility(true, inyeon, freeAvailableToday ? 1 : 0, paidCreditsRemaining);
    }
}
