package umonaz.omnibus.obituary.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.obituary.ObituaryContactErrorCode;

public final class ObituaryContactNotFoundException extends BusinessException {

    public ObituaryContactNotFoundException() {
        super(ObituaryContactErrorCode.CONTACT_NOT_FOUND);
    }
}
