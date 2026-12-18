package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public final class RewardTransactionNotOwnedException extends BusinessException {

    public RewardTransactionNotOwnedException() {
        super(AdErrorCode.REWARD_TRANSACTION_NOT_OWNED);
    }
}
