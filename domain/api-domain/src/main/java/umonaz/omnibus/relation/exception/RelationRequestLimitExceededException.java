package umonaz.omnibus.relation.exception;

import umonaz.omnibus.exception.BusinessException;

public class RelationRequestLimitExceededException extends BusinessException {

    public RelationRequestLimitExceededException() {
        super(RelationErrorCode.REQUEST_LIMIT_EXCEEDED);
    }
}
