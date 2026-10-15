package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

/**
 * 응답 기한이 지난 노크를 허가하려 할 때 발생하는 예외.
 */
public final class KnockExpiredException extends BusinessException {

    public KnockExpiredException() {
        super(KnockErrorCode.KNOCK_EXPIRED);
    }
}
