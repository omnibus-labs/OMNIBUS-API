package umonaz.omnibus.postit.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum PostItErrorCode implements ErrorCode {
    NOT_FOUND_POSTIT("postIt-001", "해당 포스트잇을 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    ATTACH_OWN_DOOR_FORBIDDEN("postIt-002", "자신의 문에 포스트잇을 붙일 수 없습니다.", HttpStatus.FORBIDDEN),
    ATTACH_TARGET_DOOR_NOT_FOUND("postIt-003", "포스트잇을 붙일 대상 문을 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    POSTIT_INVALID_REQUEST("postIt-004", "잘못된 요청입니다.", HttpStatus.BAD_REQUEST),
    OWNER_ONLY_NOT_ENTITLED("postIt-005", "「문 주인에게만 공개」는 인연이거나 별도 구매가 필요합니다.", HttpStatus.FORBIDDEN),
    POSITION_EDIT_FORBIDDEN("postIt-006", "포스트잇 위치는 문 주인만 옮길 수 있습니다.", HttpStatus.FORBIDDEN),
    OWNER_CAN_EDIT_POSITION_ONLY("postIt-007", "문 주인은 포스트잇 위치만 수정할 수 있습니다.", HttpStatus.FORBIDDEN),

    POSTIT_BLOCKED("postIt-008", "차단한 상대이거나 나를 차단한 상대의 문에는 포스트잇을 붙일 수 없어요.", HttpStatus.FORBIDDEN),

    PAYMENT_ALREADY_USED("postIt-009", "이미 사용된 결제 정보입니다.", HttpStatus.CONFLICT),

    POSTIT_DAILY_QUOTA_EXCEEDED("postIt-010", "오늘 이 문에 남길 수 있는 포스트잇을 모두 썼어요. 추가로 남기려면 구매가 필요해요.", HttpStatus.FORBIDDEN);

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
