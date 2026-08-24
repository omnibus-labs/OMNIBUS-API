package umonaz.omnibus.obituary.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.obituary.ObituaryContactErrorCode;

/**
 * 본인을 주소록에 추가하려 할 때 발생하는 예외.
 */
public final class SelfObituaryContactException extends BusinessException {

    public SelfObituaryContactException() {
        super(ObituaryContactErrorCode.SELF_CONTACT);
    }
}
