package umonaz.omnibus.obituary.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.obituary.ObituaryContactErrorCode;

/**
 * 지정한 부고 연락처가 없을 때 발생하는 예외.
 */
public final class ObituaryContactNotFoundException extends BusinessException {

    public ObituaryContactNotFoundException() {
        super(ObituaryContactErrorCode.CONTACT_NOT_FOUND);
    }
}
