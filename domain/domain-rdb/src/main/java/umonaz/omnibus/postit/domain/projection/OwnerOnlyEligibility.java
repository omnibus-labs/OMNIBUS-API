package umonaz.omnibus.postit.domain.projection;

public record OwnerOnlyEligibility(boolean canWriteOwnerOnly, boolean inyeon, boolean entitled, int remainingCredits) {

    public static OwnerOnlyEligibility of(final boolean inyeon, final boolean entitled, final int remainingCredits) {
        return new OwnerOnlyEligibility(inyeon || entitled, inyeon, entitled, remainingCredits);
    }
}
