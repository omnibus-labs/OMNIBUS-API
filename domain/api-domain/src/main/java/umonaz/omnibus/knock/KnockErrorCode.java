package umonaz.omnibus.knock;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum KnockErrorCode implements ErrorCode {
    SELF_KNOCK("KNOCK-001", "자기 자신에게는 노크할 수 없습니다.", HttpStatus.BAD_REQUEST),
    KNOCK_NOT_FOUND("KNOCK-002", "노크 알림을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    KNOCK_EXPIRED("KNOCK-003", "응답 가능 시간이 지난 노크입니다.", HttpStatus.GONE),
    ALREADY_GRANTED("KNOCK-004", "이미 방문을 허가한 노크입니다.", HttpStatus.CONFLICT),
    NOT_OWNED("KNOCK-005", "본인의 노크 알림이 아닙니다.", HttpStatus.FORBIDDEN),
    PAYMENT_ALREADY_USED("KNOCK-006", "이미 사용된 결제 정보입니다.", HttpStatus.CONFLICT);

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
