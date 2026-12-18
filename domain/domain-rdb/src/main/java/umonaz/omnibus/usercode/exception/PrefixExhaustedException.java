package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

public final class PrefixExhaustedException extends BusinessException {

    public PrefixExhaustedException() {
        super(UserCodeErrorCode.PREFIX_EXHAUSTED);
    }
}
