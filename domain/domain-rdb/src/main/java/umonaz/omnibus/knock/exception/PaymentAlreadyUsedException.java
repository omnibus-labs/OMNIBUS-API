package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

public final class PaymentAlreadyUsedException extends BusinessException {

    public PaymentAlreadyUsedException() {
        super(KnockErrorCode.PAYMENT_ALREADY_USED);
    }
}
