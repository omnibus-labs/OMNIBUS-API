package umonaz.omnibus.users.port.in;

import java.util.UUID;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface EditUserService {

    /** 사용자에게 문이 없을 때만 {@code door} 를 붙여 저장한다. 이미 있으면 붙이지 않고 그대로 돌려준다. */
    public Users attachDoorIfAbsent(final UUID userId, final Door door);
}
