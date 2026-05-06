package umonaz.omnibus.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum BusinessErrorCode implements ErrorCode{

    ENCRYPTION_FAILED("BUSINESS-001", "암호화 중 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR ),
    INVALID_SORT_TYPE( "BUSINESS-002", "해당 방식은 올바른 정렬 방식이 아닙니다.", HttpStatus.BAD_REQUEST );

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
