package umonaz.omnibus.exception;

import umonaz.omnibus.error.ErrorCode;

public final class AuthSupportTypeMismatchException extends BusinessException {

    public AuthSupportTypeMismatchException(final ErrorCode errorCode, final String message) {
        super(errorCode, message);
    }

    public AuthSupportTypeMismatchException() {
        super(AuthSupportErrorCode.UNSUPPORTED_AUTH_PARAMETER_TYPE);
    }
}
