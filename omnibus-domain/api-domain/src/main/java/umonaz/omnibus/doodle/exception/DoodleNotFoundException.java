package umonaz.omnibus.doodle.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class DoodleNotFoundException extends BusinessException{

    public DoodleNotFoundException(final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public DoodleNotFoundException( ){
        super( DoodleErrorCode.DOODLE_NOT_FOUND );
    }
}
