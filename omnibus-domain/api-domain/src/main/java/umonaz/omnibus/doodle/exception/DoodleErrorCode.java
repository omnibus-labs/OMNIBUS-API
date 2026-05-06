package umonaz.omnibus.doodle.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoodleErrorCode implements ErrorCode{

    DOODLE_NOT_FOUND("DOODLE-001", "해당 낙서를 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    DOODLE_DELETE_FAILED("DOODLE-002", "낙서를 지우는 도중 오류가 발생했어요.", HttpStatus.INTERNAL_SERVER_ERROR);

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
