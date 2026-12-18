package umonaz.omnibus.asset.exception;

import umonaz.omnibus.exception.BusinessException;

public final class AssetNotImageException extends BusinessException {

    public AssetNotImageException() {
        super(AssetErrorCode.ASSET_NOT_IMAGE);
    }
}
