package umonaz.omnibus.obituary.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.obituary.ObituaryContactErrorCode;

public final class ObituaryContactNotOwnedException extends BusinessException {

    public ObituaryContactNotOwnedException() {
        super(ObituaryContactErrorCode.NOT_OWNED);
    }
}
