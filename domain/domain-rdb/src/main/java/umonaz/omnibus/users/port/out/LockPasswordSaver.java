package umonaz.omnibus.users.port.out;

import umonaz.omnibus.users.domain.model.entity.UserLockPassword;

public interface LockPasswordSaver {

    void register(final UserLockPassword lockPassword);
}
