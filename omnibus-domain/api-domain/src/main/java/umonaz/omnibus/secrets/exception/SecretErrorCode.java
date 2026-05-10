package umonaz.omnibus.secrets.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum SecretErrorCode implements ErrorCode {
    SECRET_NOT_FOUND("SECRET-001", "등록된 비밀이 아닙니다.", HttpStatus.BAD_REQUEST),
    SECRET_NOT_SUPPORTED_TYPE("SECRET-002", "해당 값은 지원하지 않습니다!", HttpStatus.BAD_REQUEST);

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
