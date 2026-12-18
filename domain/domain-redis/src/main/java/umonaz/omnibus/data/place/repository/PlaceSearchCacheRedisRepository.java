package umonaz.omnibus.data.place.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.place.port.out.PlaceSearchCache;
import umonaz.omnibus.place.projection.PlaceView;

@Repository
@Slf4j
public class PlaceSearchCacheRedisRepository implements PlaceSearchCache {

    private static final String KEY_PREFIX = "place-search:cache:";

    private static final Duration TTL = Duration.ofHours(1);

    private static final TypeReference<List<PlaceView>> PLACE_LIST = new TypeReference<>() {};

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public PlaceSearchCacheRedisRepository(final StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Optional<List<PlaceView>> find(final String query) {
        try {
            return Optional.ofNullable(stringRedisTemplate.opsForValue().get(key(query)))
                    .map(this::deserialize);
        } catch (final Exception e) {
            log.warn(
                    "[PlaceSearchCache] 읽기에 실패해 카카오를 직접 부릅니다. cause={}",
                    e.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    @Override
    public void put(final String query, final List<PlaceView> places) {
        try {
            stringRedisTemplate.opsForValue().set(key(query), objectMapper.writeValueAsString(places), TTL);
        } catch (final Exception e) {
            log.warn("[PlaceSearchCache] 저장에 실패했습니다. cause={}", e.getClass().getSimpleName());
        }
    }

    private List<PlaceView> deserialize(final String payload) {
        try {
            return objectMapper.readValue(payload, PLACE_LIST);
        } catch (final Exception e) {
            log.warn("[PlaceSearchCache] 보관된 값을 읽지 못해 카카오를 직접 부릅니다.");
            return null;
        }
    }

    private String key(final String query) {
        return KEY_PREFIX + query;
    }
}
