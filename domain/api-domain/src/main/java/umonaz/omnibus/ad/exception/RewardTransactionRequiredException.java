package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 보상형 광고 시청 기록 없이 전단지를 지우려 할 때 발생.
 */
public final class RewardTransactionRequiredException extends BusinessException {

    public RewardTransactionRequiredException() {
        super(AdErrorCode.REWARD_TRANSACTION_REQUIRED);
    }
}
