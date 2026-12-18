package umonaz.omnibus.event;

import java.util.UUID;
import umonaz.omnibus.event.common.Event;

public record PushRequestedEvent(
        PushCategory category, UUID recipientUserId, UUID actorUserId, UUID targetId, UUID notificationId)
        implements Event {}
