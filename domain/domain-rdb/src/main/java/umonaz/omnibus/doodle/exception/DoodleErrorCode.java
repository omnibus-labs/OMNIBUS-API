package umonaz.omnibus.doodle.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoodleErrorCode implements ErrorCode {
    DOODLE_INVALID_IMAGE("DOODLE-003", "낙서 이미지는 512KB 이하의 PNG 여야 해요.", HttpStatus.BAD_REQUEST),

    DOODLE_BLOCKED("DOODLE-004", "차단한 상대이거나 나를 차단한 상대의 문에는 낙서할 수 없어요.", HttpStatus.FORBIDDEN);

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
