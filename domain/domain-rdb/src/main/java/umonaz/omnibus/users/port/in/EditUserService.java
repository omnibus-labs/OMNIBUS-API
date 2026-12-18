package umonaz.omnibus.users.port.in;

import java.util.UUID;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface EditUserService {

    public Users attachDoorIfAbsent(final UUID userId, final Door door);
}
