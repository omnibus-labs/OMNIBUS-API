package umonaz.omnibus.event;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.event.common.Event;

@Builder
public record FlyerDeletedEvent(
        UUID doorAdId, UUID doorId, UUID doorOwnerUserId, UUID deletedByUserId, LocalDateTime deletedAt)
        implements Event {}
