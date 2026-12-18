package umonaz.omnibus.place.port.out;

import java.util.UUID;

public interface PlaceSearchRateLimiter {

    boolean tryConsume(UUID userId);
}
