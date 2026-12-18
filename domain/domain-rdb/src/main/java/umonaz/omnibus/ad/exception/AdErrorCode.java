package umonaz.omnibus.ad.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public enum AdErrorCode implements ErrorCode {
    NOT_FOUND_DOOR_AD("AD-001", "해당 전단지를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    DOOR_AD_ALREADY_DELETED("AD-002", "이미 삭제된 전단지입니다.", HttpStatus.CONFLICT),
    NO_SELECTABLE_AD_IMAGE("AD-003", "부착할 수 있는 전단지 이미지가 없습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_DELETE_SOURCE("AD-004", "지원하지 않는 삭제 경로입니다.", HttpStatus.BAD_REQUEST),

    REWARD_TRANSACTION_NOT_FOUND("AD-006", "보상형 광고 시청 기록을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),

    REWARD_TRANSACTION_NOT_OWNED("AD-007", "본인의 보상형 광고 시청 기록이 아닙니다.", HttpStatus.FORBIDDEN),

    REWARD_TRANSACTION_AD_MISMATCH("AD-008", "다른 전단지를 위한 보상형 광고 시청 기록입니다.", HttpStatus.FORBIDDEN),

    REWARD_TRANSACTION_ALREADY_USED("AD-009", "이미 사용된 보상형 광고 시청 기록입니다.", HttpStatus.CONFLICT),

    SSV_SIGNATURE_INVALID("AD-010", "보상형 광고 검증 서명이 올바르지 않습니다.", HttpStatus.FORBIDDEN);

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
