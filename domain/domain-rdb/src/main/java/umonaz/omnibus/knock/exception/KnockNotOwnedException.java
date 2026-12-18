package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

public final class KnockNotOwnedException extends BusinessException {

    public KnockNotOwnedException() {
        super(KnockErrorCode.NOT_OWNED);
    }
}
