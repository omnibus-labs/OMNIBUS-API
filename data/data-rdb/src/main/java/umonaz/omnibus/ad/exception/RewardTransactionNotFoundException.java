package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 주어진 transaction_id 로 받은 SSV 콜백이 없을 때 발생.
 */
public final class RewardTransactionNotFoundException extends BusinessException {

    public RewardTransactionNotFoundException() {
        super(AdErrorCode.REWARD_TRANSACTION_NOT_FOUND);
    }
}
