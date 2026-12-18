package umonaz.omnibus.asset.exception;

import umonaz.omnibus.exception.BusinessException;

public final class AssetNotOwnedException extends BusinessException {

    public AssetNotOwnedException() {
        super(AssetErrorCode.ASSET_NOT_OWNED);
    }
}
