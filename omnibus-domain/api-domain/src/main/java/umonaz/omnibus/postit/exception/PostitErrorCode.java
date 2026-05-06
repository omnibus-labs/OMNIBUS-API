package umonaz.omnibus.postit.exception;

import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum PostitErrorCode implements ErrorCode{
    
    NOT_FOUND_POSTIT("POSTIT-001", "해당 포스트잇을 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    ATTACH_OWN_DOOR_FORBIDDEN("POSTIT-002", "자신의 문에 포스트잇을 붙일 수 없습니다.", HttpStatus.FORBIDDEN),
    ATTACH_TARGET_DOOR_NOT_FOUND("POSTIT-003", "포스트잇을 붙일 대상 문을 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    POSTIT_INVALID_REQUEST("POSTIT-004", "잘못된 요청입니다.", HttpStatus.BAD_REQUEST);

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
