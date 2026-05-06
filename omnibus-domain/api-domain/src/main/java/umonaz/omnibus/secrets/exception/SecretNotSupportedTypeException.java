package umonaz.omnibus.secrets.exception;

import umonaz.omnibus.exception.BusinessException;

public class SecretNotSupportedTypeException extends BusinessException {

    public SecretNotSupportedTypeException() {
        super( SecretErrorCode.SECRET_NOT_SUPPORTED_TYPE );
    }

}
