package umonaz.omnibus.doodle.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public class DoodleDeleteFailedException extends BusinessException {

    public DoodleDeleteFailedException(final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public DoodleDeleteFailedException( ){
        super( DoodleErrorCode.DOODLE_DELETE_FAILED );
    }
}