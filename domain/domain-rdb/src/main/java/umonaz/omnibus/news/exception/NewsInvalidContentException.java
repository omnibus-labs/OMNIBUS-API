package umonaz.omnibus.news.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.news.NewsErrorCode;

public final class NewsInvalidContentException extends BusinessException {

    public NewsInvalidContentException() {
        super(NewsErrorCode.NEWS_INVALID_CONTENT);
    }
}
