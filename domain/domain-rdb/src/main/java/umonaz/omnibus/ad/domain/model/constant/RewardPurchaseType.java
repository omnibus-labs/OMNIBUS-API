package umonaz.omnibus.ad.domain.model.constant;

public enum RewardPurchaseType {
    DOOR_AD_DELETE,

    POSTIT_ATTACH,

    POSTIT_OWNER_ONLY,

    KNOCK,

    DOODLE,

    PAID_ERASER;

    public boolean bindsToDoorAd() {
        return switch (this) {
            case DOOR_AD_DELETE -> true;
            case POSTIT_ATTACH, POSTIT_OWNER_ONLY, KNOCK, DOODLE, PAID_ERASER -> false;
        };
    }

    public boolean bindsToTargetUser() {
        return switch (this) {
            case POSTIT_ATTACH, KNOCK, DOODLE -> true;
            case DOOR_AD_DELETE, POSTIT_OWNER_ONLY, PAID_ERASER -> false;
        };
    }
}
