package umonaz.omnibus.asset.domain.converter;

import umonaz.omnibus.constant.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public class AssetTypeConverterException extends BusinessException{

    public AssetTypeConverterException( ErrorCode errorCode, String message ) {
        super(errorCode, message);
    }

}
