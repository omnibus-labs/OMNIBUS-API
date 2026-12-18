package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public class NoSelectableAdImageException extends BusinessException {

    public NoSelectableAdImageException() {
        super(AdErrorCode.NO_SELECTABLE_AD_IMAGE);
    }
}
