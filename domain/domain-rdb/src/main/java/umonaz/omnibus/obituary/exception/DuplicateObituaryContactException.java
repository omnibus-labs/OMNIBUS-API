package umonaz.omnibus.obituary.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.obituary.ObituaryContactErrorCode;

public final class DuplicateObituaryContactException extends BusinessException {

    public DuplicateObituaryContactException() {
        super(ObituaryContactErrorCode.DUPLICATE_CONTACT);
    }
}
