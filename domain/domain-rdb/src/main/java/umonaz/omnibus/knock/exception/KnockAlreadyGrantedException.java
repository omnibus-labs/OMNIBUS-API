package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

public final class KnockAlreadyGrantedException extends BusinessException {

    public KnockAlreadyGrantedException() {
        super(KnockErrorCode.ALREADY_GRANTED);
    }
}
