package umonaz.omnibus.ad.domain.projection;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("DoorAdAttachTarget — 밀린 주기를 세는 기준 시각")
class DoorAdAttachTargetTest {

    private static final LocalDateTime LAST_LOGIN = LocalDateTime.of(2026, 8, 30, 0, 0);

    @Test
    @DisplayName("한 장도 붙은 적 없으면 마지막 접속 시각이 기준이다")
    void countingBaseAt_부착이력없음_마지막접속() {
        DoorAdAttachTarget target = target(LAST_LOGIN, 0, null);

        assertThat(target.countingBaseAt()).isEqualTo(LAST_LOGIN);
    }

    @Test
    @DisplayName("마지막 부착이 마지막 접속보다 나중이면 부착 시각이 기준이다 — 이미 붙인 몫을 다시 세지 않는다")
    void countingBaseAt_부착이_접속보다_나중_부착시각() {
        LocalDateTime attached = LAST_LOGIN.plusHours(24);

        DoorAdAttachTarget target = target(LAST_LOGIN, 2, attached);

        assertThat(target.countingBaseAt()).isEqualTo(attached);
    }

    @Test
    @DisplayName("다시 접속한 뒤라면 예전 부착 시각이 아니라 마지막 접속이 기준이다")
    void countingBaseAt_접속이_부착보다_나중_접속시각() {
        DoorAdAttachTarget target = target(LAST_LOGIN, 3, LAST_LOGIN.minusDays(5));

        assertThat(target.countingBaseAt()).isEqualTo(LAST_LOGIN);
    }

    private static DoorAdAttachTarget target(
            final LocalDateTime lastLoginAt, final long activeCount, final LocalDateTime lastAttachedAt) {
        return new DoorAdAttachTarget(UUID.randomUUID(), UUID.randomUUID(), lastLoginAt, activeCount, lastAttachedAt);
    }
}
