package umonaz.omnibus.news.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.news.NewsErrorCode;

/**
 * 웹뷰가 열어서는 안 되는 주소일 때 발생하는 예외.
 *
 * <p>http · https 가 아닌 스킴과 호스트가 없는 주소를 막는다. 앱은 이 값을 그대로 웹뷰에 넘기므로
 * {@code javascript:} · {@code intent:} · {@code file:} 을 허용하면 소식 한 건으로 웹뷰 안에서 스크립트를
 * 돌리거나 단말의 다른 화면·로컬 파일을 열 수 있다.
 */
public final class NewsInvalidLinkException extends BusinessException {

    public NewsInvalidLinkException() {
        super(NewsErrorCode.NEWS_INVALID_LINK);
    }
}
