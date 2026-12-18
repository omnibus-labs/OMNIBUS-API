package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

public final class ConsentRequiredException extends BusinessException {

    public ConsentRequiredException() {
        super(UserErrorCode.CONSENT_REQUIRED);
    }
}
