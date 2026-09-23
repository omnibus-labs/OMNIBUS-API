package umonaz.omnibus.news.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.news.NewsErrorCode;

/**
 * 없는 소식을 열거나 다루려 할 때 발생하는 예외.
 *
 * <p>아직 게시하지 않은 소식에도 사용자에게는 같은 코드를 낸다. 초안이 「있긴 있다」로 답하면 ID 를 훑는 것만으로
 * 게시 전 공지의 존재가 새어 나간다.
 */
public final class NewsNotFoundException extends BusinessException {

    public NewsNotFoundException() {
        super(NewsErrorCode.NEWS_NOT_FOUND);
    }
}
