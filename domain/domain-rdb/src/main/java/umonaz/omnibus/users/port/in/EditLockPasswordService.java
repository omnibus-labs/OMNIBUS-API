package umonaz.omnibus.users.port.in;

import java.util.UUID;

public interface EditLockPasswordService {

    void change(final UUID userId, final String currentPassword, final String newPassword);
}
