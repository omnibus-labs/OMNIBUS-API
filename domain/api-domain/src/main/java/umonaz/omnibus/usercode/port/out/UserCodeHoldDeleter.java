package umonaz.omnibus.usercode.port.out;

import umonaz.omnibus.usercode.domain.model.UserCodeHold;

public interface UserCodeHoldDeleter {

    /** hold 와 그 hold 가 붙잡고 있던 번호를 함께 해제한다. */
    public void delete(final UserCodeHold hold);
}
