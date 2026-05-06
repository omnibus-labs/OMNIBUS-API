package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

public class UserNotSupportedTypeException extends BusinessException {

    public UserNotSupportedTypeException() {
        super( UserErrorCode.USER_NOT_SUPPORTED_TYPE );
    }

}
