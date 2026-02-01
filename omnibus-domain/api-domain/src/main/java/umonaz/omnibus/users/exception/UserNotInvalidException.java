package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

public final class UserNotInvalidException extends BusinessException{

    public UserNotInvalidException( final String message) {
        super( UserErrorCode.INVALID_USER , message );
    }

}
