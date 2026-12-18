package umonaz.omnibus.news.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.news.NewsErrorCode;

public final class NewsNotFoundException extends BusinessException {

    public NewsNotFoundException() {
        super(NewsErrorCode.NEWS_NOT_FOUND);
    }
}
