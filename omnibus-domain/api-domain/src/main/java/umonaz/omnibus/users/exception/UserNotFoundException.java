package umonaz.omnibus.users.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class UserNotFoundException extends BusinessException{

    public UserNotFoundException() {
        super( UserErrorCode.USER_NOT_FOUND );
    }

}
