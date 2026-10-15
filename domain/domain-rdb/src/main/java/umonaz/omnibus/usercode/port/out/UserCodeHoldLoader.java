package umonaz.omnibus.usercode.port.out;

import java.util.Optional;
import java.util.UUID;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;

public interface UserCodeHoldLoader {

    /** TTL 이 지난 hold 는 저장소에서 이미 사라졌으므로 {@link Optional#empty()} 는 곧 "만료" 다. */
    public Optional<UserCodeHold> loadById(final UUID holdId);

    /**
     * 사용자가 현재 붙잡고 있는 hold.
     *
     * <p>사용자당 하나만 유지된다. 새 hold 를 발급할 때 이전 hold 를 찾아 풀기 위해 필요하다.
     */
    public Optional<UserCodeHold> loadByUserId(final UUID userId);
}
