package umonaz.omnibus.data.place.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;

import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
@DisplayName("PlaceSearchRateLimitRedisRepository")
class PlaceSearchRateLimitRedisRepositoryTest {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private PlaceSearchRateLimitRedisRepository placeSearchRateLimitRedisRepository;

    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void bindValueOperations() {
        lenient().when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    private void givenCount(final Long count) {
        given(valueOperations.increment(anyString())).willReturn(count);
    }

    @Test
    @DisplayName("한도 안이면 통과시킨다")
    void allowsUnderLimit() {
        givenCount(60L);

        assertThat(placeSearchRateLimitRedisRepository.tryConsume(userId)).isTrue();
    }

    @Test
    @DisplayName("한도를 넘기면 막는다")
    void rejectsOverLimit() {
        givenCount(61L);

        assertThat(placeSearchRateLimitRedisRepository.tryConsume(userId)).isFalse();
    }

    @Test
    @DisplayName("창의 첫 호출에만 TTL 을 건다")
    void setsTtlOnlyOnFirstCall() {
        givenCount(1L);

        placeSearchRateLimitRedisRepository.tryConsume(userId);

        then(stringRedisTemplate).should().expire(anyString(), eq(Duration.ofMinutes(1)));
    }

    @Test
    @DisplayName("두 번째 호출부터는 TTL 을 다시 걸지 않는다")
    void doesNotRefreshTtl() {
        // 매번 다시 걸면 꾸준히 부르는 호출자의 창이 영영 닫히지 않아, 결국 아무도 통과하지 못한다.
        givenCount(2L);

        placeSearchRateLimitRedisRepository.tryConsume(userId);

        then(stringRedisTemplate).should(never()).expire(anyString(), any(Duration.class));
    }

    @Test
    @DisplayName("Redis 가 답을 주지 못하면 검색을 막지 않는다")
    void allowsWhenRedisReturnsNothing() {
        // 세션 저장소도 Redis 라, Redis 가 죽은 상황이면 로그인 자체가 서 있지 못한다. 여기서 더 막을 것이 없다.
        givenCount(null);

        assertThat(placeSearchRateLimitRedisRepository.tryConsume(userId)).isTrue();
        then(stringRedisTemplate).should(never()).expire(anyString(), any(Duration.class));
    }

    @Test
    @DisplayName("사용자마다 다른 키로 센다")
    void countsPerUser() {
        givenCount(1L);
        final ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);

        placeSearchRateLimitRedisRepository.tryConsume(userId);

        then(valueOperations).should().increment(key.capture());
        assertThat(key.getValue()).isEqualTo("place-search:rate:" + userId);
    }
}
