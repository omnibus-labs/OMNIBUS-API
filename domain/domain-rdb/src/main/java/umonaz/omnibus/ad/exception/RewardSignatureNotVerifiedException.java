package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public final class RewardSignatureNotVerifiedException extends BusinessException {

    public RewardSignatureNotVerifiedException() {
        super(AdErrorCode.SSV_SIGNATURE_INVALID);
    }
}
