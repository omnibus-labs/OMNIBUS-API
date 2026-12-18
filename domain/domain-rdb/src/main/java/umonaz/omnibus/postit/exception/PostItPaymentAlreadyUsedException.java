package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public final class PostItPaymentAlreadyUsedException extends BusinessException {

    public PostItPaymentAlreadyUsedException() {
        super(PostItErrorCode.PAYMENT_ALREADY_USED);
    }
}
