package umonaz.omnibus.door.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoorErrorCode implements ErrorCode {
    DOOR_NOT_FOUND("DOOR-001", "해당 문은 등록되지 않았어요", HttpStatus.BAD_REQUEST),
    DOOR_INVALID_SORT_TYPE("DOOR-002", "해당 방식은 올바른 정렬 방식이 아닙니다.", HttpStatus.BAD_REQUEST),
    DOOR_NOT_CREATED("DOOR-003", "문을 아직 만들지 않았어요. ", HttpStatus.BAD_REQUEST),
    DOOR_INSUFFICIENT_FREE_ERASER("DOOR-004", "사용 가능한 무료 지우개가 없어요", HttpStatus.BAD_REQUEST),
    DOOR_INVALID_ERASER_SOURCE("DOOR-005", "지원하지 않는 지우개 종류예요", HttpStatus.BAD_REQUEST);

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
