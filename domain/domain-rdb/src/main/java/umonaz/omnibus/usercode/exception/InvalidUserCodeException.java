package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

public final class InvalidUserCodeException extends BusinessException {

    public InvalidUserCodeException() {
        super(UserCodeErrorCode.INVALID_USER_CODE);
    }
}
