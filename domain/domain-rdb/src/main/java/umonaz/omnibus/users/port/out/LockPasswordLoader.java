package umonaz.omnibus.users.port.out;

import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;

public interface LockPasswordLoader {

    boolean existsByUserId(final UUID userId);

    UserLockPassword loadForUpdateByUserId(final UUID userId);
}
