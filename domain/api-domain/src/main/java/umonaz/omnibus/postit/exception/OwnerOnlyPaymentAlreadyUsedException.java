package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 다른 사용자가 이미 쓴 결제 식별자로 「문 주인에게만 공개」 권한을 적립하려 할 때 발생.
 */
public final class OwnerOnlyPaymentAlreadyUsedException extends BusinessException {

    public OwnerOnlyPaymentAlreadyUsedException() {
        super(PostItErrorCode.OWNER_ONLY_PAYMENT_ALREADY_USED);
    }
}
