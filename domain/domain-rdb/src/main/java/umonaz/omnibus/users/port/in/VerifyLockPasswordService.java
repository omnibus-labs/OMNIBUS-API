package umonaz.omnibus.users.port.in;

import java.util.UUID;

public interface VerifyLockPasswordService {

    void verify(final UUID userId, final String rawPassword);
}
