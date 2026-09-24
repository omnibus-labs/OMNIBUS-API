package umonaz.omnibus.doodle.exception;

import umonaz.omnibus.exception.BusinessException;

public final class DoodleInvalidImageException extends BusinessException {

    public DoodleInvalidImageException() {
        super(DoodleErrorCode.DOODLE_INVALID_IMAGE);
    }
}
