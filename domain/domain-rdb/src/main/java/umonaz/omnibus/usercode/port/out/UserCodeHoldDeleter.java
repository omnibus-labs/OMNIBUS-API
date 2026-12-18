package umonaz.omnibus.usercode.port.out;

import umonaz.omnibus.usercode.domain.model.UserCodeHold;

public interface UserCodeHoldDeleter {

    public void delete(final UserCodeHold hold);
}
