package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.users.UserErrorCode;

public class UserNotValidException extends BusinessException{

    public UserNotValidException(final String message) {
        super(UserErrorCode.INVALID_USER, message);
    }

}
