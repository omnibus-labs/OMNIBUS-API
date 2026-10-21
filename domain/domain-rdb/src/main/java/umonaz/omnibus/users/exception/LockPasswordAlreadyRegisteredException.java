package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

/** 이미 잠금 비밀번호가 있는데 최초 설정을 다시 요청한 경우 */
public final class LockPasswordAlreadyRegisteredException extends BusinessException {

    public LockPasswordAlreadyRegisteredException() {
        super(UserErrorCode.LOCK_PASSWORD_ALREADY_REGISTERED);
    }
}
