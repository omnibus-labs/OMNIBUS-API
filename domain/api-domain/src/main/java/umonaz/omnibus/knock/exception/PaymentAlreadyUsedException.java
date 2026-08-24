package umonaz.omnibus.knock.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.knock.KnockErrorCode;

/**
 * 다른 노크가 이미 쓴 결제 식별자로 노크하려 할 때 발생하는 예외.
 */
public final class PaymentAlreadyUsedException extends BusinessException {

    public PaymentAlreadyUsedException() {
        super(KnockErrorCode.PAYMENT_ALREADY_USED);
    }
}
