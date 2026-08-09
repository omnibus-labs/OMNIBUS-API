package umonaz.omnibus.relation.domain.policy;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 친구 요청의 보관 기간(TTL)과 재요청 횟수 제한 정책.
 *
 * <p>거절 사실을 발신자가 추론할 수 없게 하려면 "거절"과 "무응답"이 동일하게 목록에서 사라져야 한다.
 * 따라서 응답이 없는 요청도 {@code requestTtlDays} 가 지나면 만료로 간주하여 거절과 구분할 수 없게 만든다.
 */
@Getter
@Component
public class RelationRequestPolicy {

    private final int requestTtlDays;
    private final int maxRequestCount;

    public RelationRequestPolicy(
            @Value("${omnibus.relation.request-ttl-days:30}") final int requestTtlDays,
            @Value("${omnibus.relation.max-request-count:3}") final int maxRequestCount) {
        this.requestTtlDays = requestTtlDays;
        this.maxRequestCount = maxRequestCount;
    }

    /**
     * 이 시각 이전에 생성된 대기중 요청은 만료된 것으로 취급한다.
     */
    public Timestamp expirationThreshold() {
        return Timestamp.from(Instant.now().minus(requestTtlDays, ChronoUnit.DAYS));
    }

    /**
     * 만료 배치가 아직 돌지 않았더라도 조회/처리 시점에 동일한 기준을 적용하기 위한 판정.
     */
    public boolean isExpired(final Timestamp requestedAt) {
        return requestedAt != null && requestedAt.before(expirationThreshold());
    }
}
