package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 다른 사용자에게 지급된 리워드로 전단지를 지우려 할 때 발생.
 */
public final class RewardTransactionNotOwnedException extends BusinessException {

    public RewardTransactionNotOwnedException() {
        super(AdErrorCode.REWARD_TRANSACTION_NOT_OWNED);
    }
}
