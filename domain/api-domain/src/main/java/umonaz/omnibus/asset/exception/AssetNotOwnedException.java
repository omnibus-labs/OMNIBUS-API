package umonaz.omnibus.asset.exception;

import umonaz.omnibus.exception.BusinessException;

/** 다른 사용자가 업로드했거나 소유자가 없는(공용) 리소스를 개인 리소스로 연결하려 할 때. */
public final class AssetNotOwnedException extends BusinessException {

    public AssetNotOwnedException() {
        super(AssetErrorCode.ASSET_NOT_OWNED);
    }
}
