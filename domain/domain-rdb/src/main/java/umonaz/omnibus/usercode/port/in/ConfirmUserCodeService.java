package umonaz.omnibus.usercode.port.in;

import java.util.UUID;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface ConfirmUserCodeService {

    public Users confirm(final UUID userId, final UserCodeHold hold, final String requestedUserCode);
}
