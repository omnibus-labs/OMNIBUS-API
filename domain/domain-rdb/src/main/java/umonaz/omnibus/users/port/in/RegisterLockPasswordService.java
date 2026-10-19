package umonaz.omnibus.users.port.in;

import java.util.UUID;

public interface RegisterLockPasswordService {

    void register(final UUID userId, final String rawPassword);
}
