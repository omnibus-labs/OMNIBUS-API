package umonaz.omnibus.news.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.news.NewsErrorCode;

public final class NewsInvalidLinkException extends BusinessException {

    public NewsInvalidLinkException() {
        super(NewsErrorCode.NEWS_INVALID_LINK);
    }
}
