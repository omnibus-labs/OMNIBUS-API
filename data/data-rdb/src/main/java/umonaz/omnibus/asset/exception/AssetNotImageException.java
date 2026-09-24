package umonaz.omnibus.asset.exception;

import umonaz.omnibus.exception.BusinessException;

/** 이미지가 아닌 리소스를 프로필 이미지로 연결하려 할 때. */
public final class AssetNotImageException extends BusinessException {

    public AssetNotImageException() {
        super(AssetErrorCode.ASSET_NOT_IMAGE);
    }
}
