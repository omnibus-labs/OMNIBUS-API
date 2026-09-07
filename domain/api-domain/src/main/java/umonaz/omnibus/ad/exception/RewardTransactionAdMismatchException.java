package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 다른 전단지를 위해 지급된 리워드로 지우려 할 때 발생.
 */
public final class RewardTransactionAdMismatchException extends BusinessException {

    public RewardTransactionAdMismatchException() {
        super(AdErrorCode.REWARD_TRANSACTION_AD_MISMATCH);
    }
}
