package umonaz.omnibus.obituary.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.obituary.ObituaryContactErrorCode;

public final class SelfObituaryContactException extends BusinessException {

    public SelfObituaryContactException() {
        super(ObituaryContactErrorCode.SELF_CONTACT);
    }
}
