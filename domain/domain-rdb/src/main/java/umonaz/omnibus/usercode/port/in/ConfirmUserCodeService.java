package umonaz.omnibus.usercode.port.in;

import java.util.UUID;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface ConfirmUserCodeService {

    /**
     * hold 를 검증하고 고유번호를 확정한다.
     *
     * <p>hold 조회·해제는 Redis 라 트랜잭션 밖에서 처리해야 한다. 그래서 이미 조회된 hold 를 인자로 받는다.
     *
     * @return 고유번호가 확정된 사용자
     */
    public Users confirm(final UUID userId, final UserCodeHold hold, final String requestedUserCode);
}
