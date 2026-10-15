package umonaz.omnibus.news;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum NewsErrorCode implements ErrorCode {
    NEWS_NOT_FOUND("NEWS-001", "소식을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    NEWS_INVALID_CONTENT("NEWS-002", "소식 내용이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    NEWS_INVALID_LINK("NEWS-003", "웹뷰로 열 수 없는 주소입니다.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    @Override
    public String code() {
        return this.code;
    }

    @Override
    public String message() {
        return this.message;
    }

    @Override
    public HttpStatus httpStatus() {
        return this.httpStatus;
    }
}
