package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

/** 고유번호 문자열 형식이 어긋난 경우. */
public final class InvalidUserCodeException extends BusinessException {

    public InvalidUserCodeException() {
        super(UserCodeErrorCode.INVALID_USER_CODE);
    }
}
