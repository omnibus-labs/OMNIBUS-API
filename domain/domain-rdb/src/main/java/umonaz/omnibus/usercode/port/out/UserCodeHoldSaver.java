package umonaz.omnibus.usercode.port.out;

import java.util.Optional;
import java.util.UUID;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;

public interface UserCodeHoldSaver {

    public Optional<UserCodeHold> reserve(final UUID userId, final UserCode userCode);
}
