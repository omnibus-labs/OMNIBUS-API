package umonaz.omnibus.room;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum RoomErrorCode implements ErrorCode {
    ROOM_NOT_FOUND("ROOM-001", "해당 문을 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    NOT_SUPPORTED_VISIT_PERMISSION("ROOM-002", "지원하지 않는 방문 권한입니다.", HttpStatus.BAD_REQUEST),

    FORBIDDEN_NOT_INYEON("FORBIDDEN_NOT_INYEON", "인연에게만 열려 있는 방입니다.", HttpStatus.FORBIDDEN),
    FORBIDDEN_PRIVATE("FORBIDDEN_PRIVATE", "주인만 볼 수 있는 방입니다.", HttpStatus.FORBIDDEN);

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
