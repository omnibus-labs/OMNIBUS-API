package umonaz.omnibus.users.exception;

import umonaz.omnibus.common.BusinessException;
import umonaz.omnibus.users.UserErrorCode;

public class UserNotValidException extends BusinessException{

    public UserNotValidException(final String message) {
        super(UserErrorCode.INVALID_USER, message);
    }

}
