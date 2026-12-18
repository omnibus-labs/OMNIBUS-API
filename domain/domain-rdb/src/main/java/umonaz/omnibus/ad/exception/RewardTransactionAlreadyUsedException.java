package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public final class RewardTransactionAlreadyUsedException extends BusinessException {

    public RewardTransactionAlreadyUsedException() {
        super(AdErrorCode.REWARD_TRANSACTION_ALREADY_USED);
    }
}
