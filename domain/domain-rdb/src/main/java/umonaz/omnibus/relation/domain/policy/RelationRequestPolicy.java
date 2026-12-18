package umonaz.omnibus.relation.domain.policy;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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

    public Timestamp expirationThreshold() {
        return Timestamp.from(Instant.now().minus(requestTtlDays, ChronoUnit.DAYS));
    }

    public boolean isExpired(final Timestamp requestedAt) {
        return requestedAt != null && requestedAt.before(expirationThreshold());
    }
}
