package umonaz.omnibus.users.port.in;

import java.util.UUID;

public interface GetLockPasswordService {

    boolean isRegistered(final UUID userId);
}
