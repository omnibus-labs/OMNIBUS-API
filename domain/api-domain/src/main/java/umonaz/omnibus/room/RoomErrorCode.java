package umonaz.omnibus.room;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum RoomErrorCode implements ErrorCode {
    ROOM_NOT_FOUND("ROOM-001", "해당 문을 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    NOT_SUPPORTED_VISIT_PERMISSION("ROOM-002", "지원하지 않는 방문 권한입니다.", HttpStatus.BAD_REQUEST);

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
