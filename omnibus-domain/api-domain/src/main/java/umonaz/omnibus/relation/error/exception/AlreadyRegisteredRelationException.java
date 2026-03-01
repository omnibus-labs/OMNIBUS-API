package umonaz.omnibus.relation.error.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.relation.error.RelationErrorCode;

public class AlreadyRegisteredRelationException extends BusinessException {

    public AlreadyRegisteredRelationException() {
        super(RelationErrorCode.ALREADY_REGISTERED);
    }

}
