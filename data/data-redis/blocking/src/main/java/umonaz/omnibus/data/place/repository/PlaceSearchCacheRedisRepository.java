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

/**
 * 빈소 검색 결과 보관소.
 *
 * <p>한 시간 동안 같은 검색어에는 카카오를 다시 부르지 않는다. 장례식장이 새로 생기거나 이름을 바꾸는 일은 한 시간 안에 일어나지 않고, 설령
 * 일어나도 한 시간 뒤에는 반영된다. 빈소를 고르는 화면에서 그 정도 지연이 문제가 되지 않는다.
 *
 * <p>서버가 여러 대여도 Redis 하나를 함께 보므로, 한 대가 받아 둔 답을 나머지가 같이 쓴다. 인스턴스마다 메모리에 들고 있으면 절약 효과가
 * 대수만큼 나뉜다.
 *
 * <p>읽고 쓰다 Redis 가 답하지 않으면 <b>없는 셈 치고 넘어간다.</b> 보관은 아껴 쓰기 위한 것이지 정확성을 위한 것이 아니라, 여기서 막으면
 * Redis 사정으로 검색이 통째로 멈춘다.
 */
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
            // 보관한 모양이 지금 코드와 맞지 않는다. 배포로 필드가 바뀐 직후에 일어나며, TTL 이 지나면 저절로 사라진다.
            log.warn("[PlaceSearchCache] 보관된 값을 읽지 못해 카카오를 직접 부릅니다.");
            return null;
        }
    }

    /**
     * 검색어를 그대로 키에 쓴다.
     *
     * <p>Redis 키는 바이너리 안전이라 사람이 친 문자열이 그대로 들어가도 명령이 깨지지 않는다. 길이도 검색어 상한(80자)이 막고 있다.
     */
    private String key(final String query) {
        return KEY_PREFIX + query;
    }
}
