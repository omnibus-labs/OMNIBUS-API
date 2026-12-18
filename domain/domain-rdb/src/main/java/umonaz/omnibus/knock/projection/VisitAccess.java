package umonaz.omnibus.knock.projection;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Objects;

public record VisitAccess(boolean canVisit, long remainingSeconds) {

    private static final VisitAccess DENIED = new VisitAccess(false, 0L);

    public static VisitAccess of(final LocalDateTime visitExpiresAt, final ZonedDateTime now) {
        if (Objects.isNull(visitExpiresAt)) {
            return DENIED;
        }

        final long remainingSeconds =
                Duration.between(now.toLocalDateTime(), visitExpiresAt).toSeconds();
        return remainingSeconds > 0 ? new VisitAccess(true, remainingSeconds) : DENIED;
    }
}
