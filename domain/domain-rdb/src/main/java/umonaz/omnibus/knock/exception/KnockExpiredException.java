package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

public final class KnockExpiredException extends BusinessException {

    public KnockExpiredException() {
        super(KnockErrorCode.KNOCK_EXPIRED);
    }
}
