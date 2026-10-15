package umonaz.omnibus.doodle.exception;

import umonaz.omnibus.exception.BusinessException;

public final class DoodleBlockedException extends BusinessException {

    public DoodleBlockedException() {
        super(DoodleErrorCode.DOODLE_BLOCKED);
    }
}
