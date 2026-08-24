package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

/**
 * 이미 허가한 노크를 다시 허가하려 할 때 발생하는 예외.
 */
public final class KnockAlreadyGrantedException extends BusinessException {

    public KnockAlreadyGrantedException() {
        super(KnockErrorCode.ALREADY_GRANTED);
    }
}
