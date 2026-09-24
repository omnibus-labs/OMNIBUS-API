package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

/**
 * 없는 노크 알림을 허가·삭제하려 할 때 발생하는 예외.
 */
public final class KnockNotFoundException extends BusinessException {

    public KnockNotFoundException() {
        super(KnockErrorCode.KNOCK_NOT_FOUND);
    }
}
