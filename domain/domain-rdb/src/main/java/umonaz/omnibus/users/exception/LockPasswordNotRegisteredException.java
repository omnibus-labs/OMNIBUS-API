package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

/** 잠금 비밀번호 없이 검증·변경을 요청한 경우 */
public final class LockPasswordNotRegisteredException extends BusinessException {

    public LockPasswordNotRegisteredException() {
        super(UserErrorCode.LOCK_PASSWORD_NOT_REGISTERED);
    }
}
