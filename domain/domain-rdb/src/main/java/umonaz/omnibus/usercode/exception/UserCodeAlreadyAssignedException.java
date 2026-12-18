package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

public final class UserCodeAlreadyAssignedException extends BusinessException {

    public UserCodeAlreadyAssignedException() {
        super(UserCodeErrorCode.USER_CODE_ALREADY_ASSIGNED);
    }
}
