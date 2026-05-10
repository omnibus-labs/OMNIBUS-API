package umonaz.omnibus.timeline.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum TimeLineErrorCode implements ErrorCode {
    TIME_LINE_NOT_FOUND("TIMELINE-001", "등록된 인생 연혁이 아닙니다.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
