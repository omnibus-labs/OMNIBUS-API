package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

public final class SelfKnockException extends BusinessException {

    public SelfKnockException() {
        super(KnockErrorCode.SELF_KNOCK);
    }
}
