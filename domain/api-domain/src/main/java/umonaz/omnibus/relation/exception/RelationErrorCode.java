package umonaz.omnibus.relation.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum RelationErrorCode implements ErrorCode {
    LIMIT_EXCEEDED("RELATION-001", "인연은 최대 50명까지 맺을 수 있습니다.", HttpStatus.BAD_REQUEST),
    ALREADY_REGISTERED("RELATION-002", "이미 등록된 인연입니다.", HttpStatus.BAD_REQUEST),
    RELATION_NOT_FOUND("RELATION-003", "등록된 요청이 아닙니다.", HttpStatus.BAD_REQUEST),
    RELATION_DELETE_FAILED("RELATION-004", "요청을 지우는 도중 오류가 발생했어요.", HttpStatus.INTERNAL_SERVER_ERROR),
    RELATION_INVALID_REQUEST("RELATION-005", "잘못된 요청입니다.", HttpStatus.BAD_REQUEST),
    RELATION_NOT_SUPPORTED("RELATION-006", "해당 값은 지원하지 않습니다!", HttpStatus.BAD_REQUEST),
    // 거절/만료 여부를 추론할 수 없도록 사유를 밝히지 않는 중립적인 문구를 사용한다.
    REQUEST_LIMIT_EXCEEDED("RELATION-007", "지금은 이 사용자에게 친구 요청을 보낼 수 없어요.", HttpStatus.TOO_MANY_REQUESTS);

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
