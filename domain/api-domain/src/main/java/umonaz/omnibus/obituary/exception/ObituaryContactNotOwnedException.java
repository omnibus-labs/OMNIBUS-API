package umonaz.omnibus.obituary.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.obituary.ObituaryContactErrorCode;

/**
 * 남이 등록한 부고 연락처를 건드리려 할 때 발생하는 예외.
 */
public final class ObituaryContactNotOwnedException extends BusinessException {

    public ObituaryContactNotOwnedException() {
        super(ObituaryContactErrorCode.NOT_OWNED);
    }
}
