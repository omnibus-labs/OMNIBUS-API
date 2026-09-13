package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 비인연이 오늘 이 문에 쓸 무료 1회를 이미 썼고, 이 문에 쓸 유료 크레딧도 없을 때 발생.
 */
public final class PostItDailyQuotaExceededException extends BusinessException {

    public PostItDailyQuotaExceededException() {
        super(PostItErrorCode.POSTIT_DAILY_QUOTA_EXCEEDED);
    }
}
