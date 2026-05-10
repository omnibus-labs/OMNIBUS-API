package umonaz.omnibus.decoration.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoorDecorationErrorCode implements ErrorCode {
    DOOR_DECORATION_NOT_FOUND("DECORATION-001", "해당 문 꾸미기 아이템을 찾을 수 없어요.", HttpStatus.BAD_REQUEST),
    DOOR_DECORATION_INVALID_TYPE("DECORATION-002", "해당 타입의 문 꾸미기 아이템이 아닙니다.", HttpStatus.BAD_REQUEST),
    DOOR_DECORATION_RESPONSE_MAPPING_FAILED("DECORATION-003", "응답 DTO 변환 중 예기치 못한 오류가 발생했습니다.", HttpStatus.BAD_REQUEST);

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
