package umonaz.omnibus.relation.exception;

import umonaz.omnibus.exception.BusinessException;

public class AlreadyRegisteredRelationException extends BusinessException {

    public AlreadyRegisteredRelationException() {
        super(RelationErrorCode.ALREADY_REGISTERED);
    }

}
