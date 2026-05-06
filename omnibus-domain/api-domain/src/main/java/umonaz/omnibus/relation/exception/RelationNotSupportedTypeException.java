package umonaz.omnibus.relation.exception;

import umonaz.omnibus.exception.BusinessException;

public class RelationNotSupportedTypeException extends BusinessException {

    public RelationNotSupportedTypeException() {
        super( RelationErrorCode.RELATION_NOT_SUPPORTED );
    }

}
