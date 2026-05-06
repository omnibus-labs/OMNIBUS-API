package umonaz.omnibus.relation.exception;

import umonaz.omnibus.exception.BusinessException;

public class LimitExceededRelationException extends BusinessException {

    public LimitExceededRelationException() {
        super(RelationErrorCode.LIMIT_EXCEEDED);
    }

}
