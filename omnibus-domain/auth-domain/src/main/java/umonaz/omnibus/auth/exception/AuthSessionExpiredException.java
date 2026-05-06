package umonaz.omnibus.auth.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class AuthSessionExpiredException extends BusinessException{

    public AuthSessionExpiredException(final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public AuthSessionExpiredException( ){
        super( AuthErrorCode.AUTH_TOKEN_NOT_FOUND );
    }
}
