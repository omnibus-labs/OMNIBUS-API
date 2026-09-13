package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 이미 다른 사용자(또는 다른 문)에 쓴 결제 식별자로 포스트잇 유료 권한을 적립하려 할 때 발생.
 *
 * <p>「문 주인에게만 공개」 권한과 「추가 작성 1회」 크레딧이 함께 쓴다.
 */
public final class PostItPaymentAlreadyUsedException extends BusinessException {

    public PostItPaymentAlreadyUsedException() {
        super(PostItErrorCode.PAYMENT_ALREADY_USED);
    }
}
