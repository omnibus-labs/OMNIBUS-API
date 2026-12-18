package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public final class RewardTransactionAdMismatchException extends BusinessException {

    public RewardTransactionAdMismatchException() {
        super(AdErrorCode.REWARD_TRANSACTION_AD_MISMATCH);
    }
}
