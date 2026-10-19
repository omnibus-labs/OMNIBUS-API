package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

/** 잠금 비밀번호가 틀린 경우 */
public final class LockPasswordMismatchException extends BusinessException {

    public LockPasswordMismatchException() {
        super(UserErrorCode.LOCK_PASSWORD_MISMATCH);
    }
}
