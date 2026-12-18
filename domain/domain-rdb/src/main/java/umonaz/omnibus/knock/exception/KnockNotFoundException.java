package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

public final class KnockNotFoundException extends BusinessException {

    public KnockNotFoundException() {
        super(KnockErrorCode.KNOCK_NOT_FOUND);
    }
}
