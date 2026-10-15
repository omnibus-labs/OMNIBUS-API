package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

/** prefix 가 영문 2~10자가 아닌 경우. */
public final class InvalidPrefixException extends BusinessException {

    public InvalidPrefixException() {
        super(UserCodeErrorCode.INVALID_PREFIX);
    }
}
