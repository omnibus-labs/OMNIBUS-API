package umonaz.omnibus.obituary.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.obituary.ObituaryContactErrorCode;

/**
 * 이미 주소록에 있는 사람을 다시 추가하려 할 때 발생하는 예외.
 */
public final class DuplicateObituaryContactException extends BusinessException {

    public DuplicateObituaryContactException() {
        super(ObituaryContactErrorCode.DUPLICATE_CONTACT);
    }
}
