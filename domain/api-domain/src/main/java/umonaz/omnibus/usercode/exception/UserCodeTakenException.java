package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

/** 확정 경합에서 밀려 유니크 제약에 걸린 경우. */
public final class UserCodeTakenException extends BusinessException {

    public UserCodeTakenException() {
        super(UserCodeErrorCode.USER_CODE_TAKEN);
    }
}
