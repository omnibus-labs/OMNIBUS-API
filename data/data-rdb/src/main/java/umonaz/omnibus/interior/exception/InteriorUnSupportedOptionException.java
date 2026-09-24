package umonaz.omnibus.interior.exception;

import umonaz.omnibus.exception.BusinessException;

public final class InteriorUnSupportedOptionException extends BusinessException {

    public InteriorUnSupportedOptionException() {
        super(InteriorErrorCode.INTERIOR_UN_SUPPORTED_OPTION);
    }
}
