package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

public final class HoldMismatchException extends BusinessException {

    public HoldMismatchException() {
        super(UserCodeErrorCode.HOLD_MISMATCH);
    }
}
