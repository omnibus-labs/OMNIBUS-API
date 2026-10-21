package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

/** 연속 실패로 잠긴 동안 검증·변경을 요청한 경우 */
public final class LockPasswordAttemptsExceededException extends BusinessException {

    public LockPasswordAttemptsExceededException() {
        super(UserErrorCode.LOCK_PASSWORD_ATTEMPTS_EXCEEDED);
    }
}
