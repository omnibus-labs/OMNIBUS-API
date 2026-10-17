package umonaz.omnibus.global.security.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.session.Session;
import org.springframework.session.data.redis.RedisSessionRepository;

@DisplayName("RedisSessionConfig — 세션 유효 시간")
class RedisSessionConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withBean(RedisConnectionFactory.class, () -> mock(RedisConnectionFactory.class))
            .withUserConfiguration(RedisSessionConfig.class);

    @Test
    @DisplayName("새 세션은 마지막 요청 뒤 60분 동안 유효하다")
    void newSession_expiresAfterSixtyMinutesOfInactivity() {
        contextRunner.run(context -> {
            RedisSessionRepository repository = context.getBean(RedisSessionRepository.class);

            Session session = repository.createSession();

            assertThat(session.getMaxInactiveInterval()).isEqualTo(Duration.ofMinutes(60));
        });
    }
}
