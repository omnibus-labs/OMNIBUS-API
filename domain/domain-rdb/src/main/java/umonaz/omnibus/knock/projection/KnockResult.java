package umonaz.omnibus.knock.projection;

import java.util.UUID;
import umonaz.omnibus.knock.rdb.entity.Knock;

public record KnockResult(UUID knockNotificationId, boolean requiresPayment, boolean blockedNoNotification) {

    public static KnockResult of(final Knock knock) {
        return new KnockResult(knock.getId(), false, false);
    }

    public static KnockResult paymentRequired() {
        return new KnockResult(null, true, false);
    }
}
