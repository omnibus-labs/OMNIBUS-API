package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

public final class InvalidPrefixException extends BusinessException {

    public InvalidPrefixException() {
        super(UserCodeErrorCode.INVALID_PREFIX);
    }
}
