package umonaz.omnibus.notification;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum NotificationErrorCode implements ErrorCode {
    DOOR_ACTIVITY_NOT_FOUND("NOTIFICATION-001", "알림을 찾을 수 없습니다.", HttpStatus.NOT_FOUND);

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
