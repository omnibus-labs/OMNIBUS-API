package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

/**
 * 자기 자신의 문을 노크하려 할 때 발생하는 예외.
 */
public final class SelfKnockException extends BusinessException {

    public SelfKnockException() {
        super(KnockErrorCode.SELF_KNOCK);
    }
}
