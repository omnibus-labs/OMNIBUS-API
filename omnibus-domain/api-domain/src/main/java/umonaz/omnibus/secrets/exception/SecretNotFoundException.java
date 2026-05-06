package umonaz.omnibus.secrets.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class SecretNotFoundException extends BusinessException{

    public SecretNotFoundException( ) {
        super( SecretErrorCode.SECRET_NOT_FOUND );
    }

}
