package umonaz.omnibus.knock.projection;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.knock.rdb.entity.Knock;
import umonaz.omnibus.users.domain.model.entity.Users;

public record KnockNotification(
        UUID knockId,
        UUID userId,
        String name,
        String userCode,
        String profileImageUrl,
        LocalDateTime occurredAt,
        LocalDateTime expiresAt,
        LocalDateTime grantedAt,
        LocalDateTime visitExpiresAt) {

    public static KnockNotification received(final Knock knock) {
        return of(knock, knock.getKnocker(), knock.getKnockedAt(), knock.getExpiresAt());
    }

    public static KnockNotification visitGranted(final Knock knock) {
        return of(knock, knock.getDoorOwner(), knock.getGrantedAt(), knock.getVisitExpiresAt());
    }

    public static KnockNotification grantIssued(final Knock knock) {
        return of(knock, knock.getKnocker(), knock.getGrantedAt(), knock.getVisitExpiresAt());
    }

    private static KnockNotification of(
            final Knock knock, final Users counterpart, final LocalDateTime occurredAt, final LocalDateTime expiresAt) {
        return new KnockNotification(
                knock.getId(),
                counterpart.getId(),
                counterpart.getName(),
                counterpart.getUserCode(),
                Objects.isNull(counterpart.getImage())
                        ? null
                        : counterpart.getImage().getFullURI(),
                occurredAt,
                expiresAt,
                knock.getGrantedAt(),
                knock.getVisitExpiresAt());
    }
}
