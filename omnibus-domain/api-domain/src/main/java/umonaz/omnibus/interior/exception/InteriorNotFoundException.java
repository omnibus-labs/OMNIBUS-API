package umonaz.omnibus.interior.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class InteriorNotFoundException extends BusinessException{

    public InteriorNotFoundException(final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public InteriorNotFoundException(){
        super( InteriorErrorCode.INTERIOR_NOT_FOUND);
    }
}
