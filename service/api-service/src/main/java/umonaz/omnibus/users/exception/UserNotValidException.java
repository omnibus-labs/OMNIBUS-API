package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

public class UserNotValidException extends BusinessException {

    public UserNotValidException(final String message) {
        super(UserErrorCode.INVALID_USER, message);
    }
}
