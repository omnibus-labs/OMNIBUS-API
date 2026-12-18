package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

public final class UserCodeTakenException extends BusinessException {

    public UserCodeTakenException() {
        super(UserCodeErrorCode.USER_CODE_TAKEN);
    }
}
