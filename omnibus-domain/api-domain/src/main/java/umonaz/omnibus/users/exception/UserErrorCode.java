package umonaz.omnibus.users.exception;

import org.springframework.http.HttpStatus;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.constant.error.ErrorCode;

@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum UserErrorCode implements ErrorCode{
    
    INVALID_USER("USER-001", "사용자 검증 중, 오류가 발생했습니다.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    @Override
    public String code() { return code; }

    @Override
    public String message() { return message; }

    @Override
    public HttpStatus httpStatus() { return httpStatus; }

}
