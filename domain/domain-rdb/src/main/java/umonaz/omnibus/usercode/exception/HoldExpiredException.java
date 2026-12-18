package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

public final class HoldExpiredException extends BusinessException {

    public HoldExpiredException() {
        super(UserCodeErrorCode.HOLD_EXPIRED);
    }
}
