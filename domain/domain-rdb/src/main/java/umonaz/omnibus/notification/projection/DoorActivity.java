package umonaz.omnibus.notification.projection;

import java.sql.Timestamp;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.notification.rdb.entity.DoorActivityNotification;
import umonaz.omnibus.users.domain.model.entity.Users;

public record DoorActivity(
        UUID notificationId,
        UUID actorUserId,
        String actorName,
        String actorUserCode,
        String actorProfileImageUrl,
        DoorActivityType activityType,
        UUID relatedEntityId,
        Timestamp occurredAt,
        boolean read) {

    public static DoorActivity of(final DoorActivityNotification notification) {
        final Users actor = notification.getActor();
        return new DoorActivity(
                notification.getId(),
                actor.getId(),
                actor.getName(),
                actor.getUserCode(),
                Objects.isNull(actor.getImage()) ? null : actor.getImage().getFullURI(),
                notification.getActivityType(),
                notification.getRelatedEntityId(),
                notification.getCreatedAt(),
                notification.isRead());
    }
}
