package umonaz.omnibus.obituary;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum ObituaryContactErrorCode implements ErrorCode {
    CONTACT_NOT_FOUND("OBITUARY-CONTACT-004", "등록된 부고 연락처가 아닙니다.", HttpStatus.NOT_FOUND),
    DUPLICATE_CONTACT("OBITUARY-CONTACT-005", "이미 주소록에 등록된 분입니다.", HttpStatus.CONFLICT),
    NOT_OWNED("OBITUARY-CONTACT-006", "본인이 등록한 부고 연락처만 삭제할 수 있습니다.", HttpStatus.FORBIDDEN),
    SELF_CONTACT("OBITUARY-CONTACT-007", "본인은 주소록에 추가할 수 없습니다.", HttpStatus.BAD_REQUEST);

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
