package umonaz.omnibus.asset.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class AssetNotFoundException extends BusinessException{

    public AssetNotFoundException( final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

    public AssetNotFoundException( ){
        super( AssetErrorCode.IMAGE_NOT_FOUND );
    }
}
