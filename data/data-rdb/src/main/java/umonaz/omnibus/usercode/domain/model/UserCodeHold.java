package umonaz.omnibus.usercode.domain.model;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;

/**
 * 확정 전 임시 예약(soft hold).
 *
 * <p>미리보기 시점에 번호를 붙잡아 두어 화면에 보인 번호가 확정까지 유지되도록 한다. hold 가 없으면 preview 만 보고 확정하는 사용자가 자주 실패한다.
 *
 * <p>TTL 이 지나면 저장소가 알아서 지우므로 별도 cleanup 배치가 없다. 확정 시점에 hold 가 조회되지 않으면 곧 만료된 것이다.
 */
@Builder
public record UserCodeHold(UUID holdId, UUID userId, UserCode userCode, OffsetDateTime expiresAt) {

    /** hold 유효 시간. 고유번호 화면에서 PIN 설정으로 넘어가기까지 충분하면서, 번호를 오래 묶어두지 않는 값. */
    public static final Duration TTL = Duration.ofMinutes(10);
}
