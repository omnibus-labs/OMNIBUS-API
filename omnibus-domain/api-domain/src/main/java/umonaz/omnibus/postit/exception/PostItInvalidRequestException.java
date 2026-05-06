package umonaz.omnibus.postit.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public class PostItInvalidRequestException extends BusinessException {

    public PostItInvalidRequestException(final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public PostItInvalidRequestException( ){
        super( PostitErrorCode.POSTIT_INVALID_REQUEST );
    }
}