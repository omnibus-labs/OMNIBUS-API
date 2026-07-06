package umonaz.omnibus.users.port.in;

import java.util.UUID;

public interface DeleteUserService {

    void withdraw(UUID userId);
}
