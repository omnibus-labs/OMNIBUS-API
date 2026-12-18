package umonaz.omnibus.data.place.repository;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.place.port.out.PlaceSearchRateLimiter;

@Repository
@RequiredArgsConstructor
public class PlaceSearchRateLimitRedisRepository implements PlaceSearchRateLimiter {

    private static final String KEY_PREFIX = "place-search:rate:";

    private static final Duration WINDOW = Duration.ofMinutes(1);

    private static final long LIMIT = 60L;

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean tryConsume(final UUID userId) {
        final String key = KEY_PREFIX + userId;
        final Long count = stringRedisTemplate.opsForValue().increment(key);

        if (Objects.isNull(count)) {
            return true;
        }

        if (count == 1L) {
            stringRedisTemplate.expire(key, WINDOW);
        }

        return count <= LIMIT;
    }
}
