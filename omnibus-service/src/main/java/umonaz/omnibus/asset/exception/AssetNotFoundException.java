package umonaz.omnibus.asset.exception;

import umonaz.omnibus.constant.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class AssetNotFoundException extends BusinessException{

    public AssetNotFoundException( final ErrorCode errorCode, final String message ) {
        super( errorCode, message );
    }

}
