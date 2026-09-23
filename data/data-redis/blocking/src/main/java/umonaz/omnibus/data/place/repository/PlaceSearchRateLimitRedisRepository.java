package umonaz.omnibus.data.place.repository;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.place.port.out.PlaceSearchRateLimiter;

/**
 * 빈소 위치 검색 호출량 제한. 사용자별 고정 창(fixed window) 카운터다.
 *
 * <p>메모리 카운터가 아니라 Redis 를 쓰는 이유는 서버가 여러 대로 뜨기 때문이다. 인스턴스마다 따로 세면 대수만큼 상한이 늘고, 배포 때 인스턴스가
 * 바뀌면 세던 값이 사라진다.
 *
 * <p>키 하나에 {@code INCR} 을 걸고 처음 만들어질 때만 TTL 을 준다. 매번 TTL 을 다시 걸면 1초에 한 번씩 꾸준히 부르는 호출자의 창이 영영
 * 닫히지 않아, 결국 아무도 통과하지 못하는 상태가 된다.
 *
 * <p>창을 슬라이딩으로 만들지 않았다. 창이 바뀌는 순간에 최대 두 배까지 몰릴 수 있다는 뜻인데, 여기서 막으려는 것은 「초 단위로 정확한 유량」이 아니라
 * 「한 사람이 하루치 카카오 할당량을 혼자 태우는 것」이라 그 정도 오차는 값을 치를 이유가 되지 않는다.
 */
@Repository
@RequiredArgsConstructor
public class PlaceSearchRateLimitRedisRepository implements PlaceSearchRateLimiter {

    private static final String KEY_PREFIX = "place-search:rate:";

    /** 창의 길이. */
    private static final Duration WINDOW = Duration.ofMinutes(1);

    /**
     * 창 하나에 허용할 호출 수.
     *
     * <p>앱은 검색어 입력을 500ms 디바운스해 보내므로, 사람이 주소 한 줄을 치는 동안 나가는 요청은 많아야 열 몇 건이다. 60 은 사람의 검색을
     * 막지 않으면서 스크립트가 분당 수천 건을 긁는 것은 끊는 선이다.
     */
    private static final long LIMIT = 60L;

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean tryConsume(final UUID userId) {
        final String key = KEY_PREFIX + userId;
        final Long count = stringRedisTemplate.opsForValue().increment(key);

        if (Objects.isNull(count)) {
            // Redis 가 답을 주지 못한 경우다. 검색을 막는 쪽이 아니라 통과시키는 쪽을 고른다.
            // 세션 저장소도 Redis 라, Redis 가 죽은 상황이면 어차피 로그인 자체가 서 있지 못한다.
            return true;
        }

        if (count == 1L) {
            stringRedisTemplate.expire(key, WINDOW);
        }

        return count <= LIMIT;
    }
}
