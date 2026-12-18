package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public final class PostItDailyQuotaExceededException extends BusinessException {

    public PostItDailyQuotaExceededException() {
        super(PostItErrorCode.POSTIT_DAILY_QUOTA_EXCEEDED);
    }
}
