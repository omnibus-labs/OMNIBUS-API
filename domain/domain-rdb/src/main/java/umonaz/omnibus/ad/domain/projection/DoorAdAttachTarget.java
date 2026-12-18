package umonaz.omnibus.ad.domain.projection;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record DoorAdAttachTarget(
        UUID doorId, UUID doorOwnerUserId, LocalDateTime lastLoginAt, long activeCount, LocalDateTime lastAttachedAt) {

    public LocalDateTime countingBaseAt() {
        if (Objects.isNull(lastAttachedAt) || lastAttachedAt.isBefore(lastLoginAt)) {
            return lastLoginAt;
        }
        return lastAttachedAt;
    }
}
