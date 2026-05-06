package umonaz.omnibus.relation.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public class RelationInvalidRequestException extends BusinessException {

    public RelationInvalidRequestException(final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public RelationInvalidRequestException( ){
        super( RelationErrorCode.RELATION_INVALID_REQUEST );
    }
}