package umonaz.omnibus.news.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.news.NewsErrorCode;

/**
 * 소식의 종류와 내용이 맞지 않을 때 발생하는 예외.
 *
 * <p>제목이 비었거나 상한을 넘은 경우, NATIVE 인데 본문이 없는 경우가 여기 걸린다.
 */
public final class NewsInvalidContentException extends BusinessException {

    public NewsInvalidContentException() {
        super(NewsErrorCode.NEWS_INVALID_CONTENT);
    }
}
