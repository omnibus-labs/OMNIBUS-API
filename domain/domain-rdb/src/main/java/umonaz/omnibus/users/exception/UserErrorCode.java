package umonaz.omnibus.users.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum UserErrorCode implements ErrorCode {
    INVALID_USER("USER-001", "사용자 검증 중, 오류가 발생했습니다.", HttpStatus.BAD_REQUEST),
    USER_NOT_SUPPORTED_TYPE("USER-002", "해당 값은 지원하지 않습니다!", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND("USER-003", "등록된 사용자가 아닙니다.", HttpStatus.BAD_REQUEST),
    CONSENT_REQUIRED("USER-010", "필수 동의 항목에 모두 동의해야 가입할 수 있어요.", HttpStatus.BAD_REQUEST),
    STORAGE_QUOTA_EXCEEDED("USER-STORAGE-001", "저장 용량이 부족합니다.", HttpStatus.PAYLOAD_TOO_LARGE),
    LOCK_PASSWORD_MISMATCH("USER-LOCK-001", "비밀번호가 일치하지 않습니다.", HttpStatus.BAD_REQUEST),
    LOCK_PASSWORD_ALREADY_REGISTERED("USER-LOCK-002", "이미 잠금 비밀번호를 설정했습니다.", HttpStatus.CONFLICT),
    LOCK_PASSWORD_NOT_REGISTERED("USER-LOCK-003", "잠금 비밀번호를 먼저 설정해 주세요.", HttpStatus.CONFLICT),
    LOCK_PASSWORD_ATTEMPTS_EXCEEDED(
            "USER-LOCK-004", "비밀번호를 여러 번 틀렸습니다. 잠시 후 다시 시도해 주세요.", HttpStatus.TOO_MANY_REQUESTS);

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
