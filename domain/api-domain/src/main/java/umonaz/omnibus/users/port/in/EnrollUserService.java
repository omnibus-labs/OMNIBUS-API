package umonaz.omnibus.users.port.in;

import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface EnrollUserService {

    Users enroll(UUID userId);
}
