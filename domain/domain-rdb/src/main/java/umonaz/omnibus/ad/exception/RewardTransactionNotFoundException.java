package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public final class RewardTransactionNotFoundException extends BusinessException {

    public RewardTransactionNotFoundException() {
        super(AdErrorCode.REWARD_TRANSACTION_NOT_FOUND);
    }
}
