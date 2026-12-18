package umonaz.omnibus.usercode.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum UserCodeErrorCode implements ErrorCode {
    INVALID_PREFIX("USERCODE-001", "고유번호 이름은 영문 2~10자로 입력해 주세요.", HttpStatus.BAD_REQUEST),

    INVALID_USER_CODE("USERCODE-002", "고유번호 형식이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),

    PREFIX_EXHAUSTED("USERCODE-003", "해당 이름의 고유번호가 모두 사용 중입니다. 다른 이름을 입력해 주세요.", HttpStatus.CONFLICT),

    USER_CODE_ALREADY_ASSIGNED("USERCODE-004", "이미 고유번호가 확정된 사용자입니다.", HttpStatus.CONFLICT),

    HOLD_EXPIRED("USERCODE-005", "고유번호 예약 시간이 지났습니다. 다시 생성해 주세요.", HttpStatus.CONFLICT),

    HOLD_MISMATCH("USERCODE-006", "예약 정보가 일치하지 않습니다. 다시 생성해 주세요.", HttpStatus.CONFLICT),

    USER_CODE_TAKEN("USERCODE-007", "방금 다른 사용자가 사용한 고유번호입니다. 다시 생성해 주세요.", HttpStatus.CONFLICT);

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
