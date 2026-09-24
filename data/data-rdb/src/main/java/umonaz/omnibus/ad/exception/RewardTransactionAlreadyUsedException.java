package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 이미 쓴 리워드로 전단지를 다시 지우려 할 때 발생.
 */
public final class RewardTransactionAlreadyUsedException extends BusinessException {

    public RewardTransactionAlreadyUsedException() {
        super(AdErrorCode.REWARD_TRANSACTION_ALREADY_USED);
    }
}
