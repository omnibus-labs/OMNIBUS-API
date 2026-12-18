package umonaz.omnibus.usercode.port.out;

import java.util.Optional;
import java.util.UUID;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;

public interface UserCodeHoldLoader {

    public Optional<UserCodeHold> loadById(final UUID holdId);

    public Optional<UserCodeHold> loadByUserId(final UUID userId);
}
