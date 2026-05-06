package umonaz.omnibus.relation.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class RelationNotFoundException extends BusinessException{

    public RelationNotFoundException(final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public RelationNotFoundException( ){
        super( RelationErrorCode.RELATION_NOT_FOUND );
    }
}
