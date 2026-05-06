package umonaz.omnibus.relation.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public class RelationDeleteFailedException extends BusinessException {

    public RelationDeleteFailedException(final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public RelationDeleteFailedException( ){
        super( RelationErrorCode.RELATION_DELETE_FAILED );
    }
}