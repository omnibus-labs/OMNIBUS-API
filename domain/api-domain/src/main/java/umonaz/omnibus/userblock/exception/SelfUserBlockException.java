package umonaz.omnibus.userblock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.userblock.UserBlockErrorCode;

/**
 * 자기 자신을 차단하려 할 때 발생하는 예외.
 */
public final class SelfUserBlockException extends BusinessException {

    public SelfUserBlockException() {
        super(UserBlockErrorCode.SELF_BLOCK);
    }
}
