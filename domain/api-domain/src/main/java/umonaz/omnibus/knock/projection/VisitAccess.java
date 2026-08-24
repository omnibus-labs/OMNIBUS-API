package umonaz.omnibus.knock.projection;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * 특정 문에 대한 방문 가능 여부.
 *
 * <p>방 입장 판단({@code GET /api/rooms/{targetUserId}/entry-eligibility})과는 다른 값이다. 그쪽은 문 주인이 정한
 * 방문 권한 설정을 보고, 이쪽은 노크로 받은 한시적 허가가 아직 살아 있는지를 본다.
 *
 * @param canVisit 방문할 수 있으면 true
 * @param remainingSeconds 남은 시간(초). 방문할 수 없으면 0
 */
public record VisitAccess(boolean canVisit, long remainingSeconds) {

    private static final VisitAccess DENIED = new VisitAccess(false, 0L);

    /**
     * 가장 늦은 방문 기한으로 판정한다.
     *
     * <p>기한이 없거나 이미 지났으면 남은 시간을 0 으로 내린다. 음수 초를 그대로 내려보내면 클라이언트가 카운트다운을 거꾸로 돌린다.
     */
    public static VisitAccess of(final LocalDateTime visitExpiresAt, final ZonedDateTime now) {
        if (Objects.isNull(visitExpiresAt)) {
            return DENIED;
        }

        final long remainingSeconds =
                Duration.between(now.toLocalDateTime(), visitExpiresAt).toSeconds();
        return remainingSeconds > 0 ? new VisitAccess(true, remainingSeconds) : DENIED;
    }
}
