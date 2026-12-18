package umonaz.omnibus.usercode.domain.model;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UserCodeHold(UUID holdId, UUID userId, UserCode userCode, OffsetDateTime expiresAt) {

    public static final Duration TTL = Duration.ofMinutes(10);
}
