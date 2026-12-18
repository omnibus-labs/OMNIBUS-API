package umonaz.omnibus.userblock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.userblock.UserBlockErrorCode;

public final class SelfUserBlockException extends BusinessException {

    public SelfUserBlockException() {
        super(UserBlockErrorCode.SELF_BLOCK);
    }
}
