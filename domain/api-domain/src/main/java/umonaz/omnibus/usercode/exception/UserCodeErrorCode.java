package umonaz.omnibus.usercode.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

/**
 * 회원가입 고유번호 오류.
 *
 * <p>앱이 상황별로 다르게 반응해야 해서(토스트 후 재생성 / 다음 단계로 이동 / 입력 수정) 변형마다 코드를 분리했다. 코드 문자열은 저장소 관례인 {@code
 * {도메인}-{번호}} 를 따른다.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum UserCodeErrorCode implements ErrorCode {
    /** 요청서의 INVALID_PREFIX. */
    INVALID_PREFIX("USERCODE-001", "고유번호 이름은 영문 2~10자로 입력해 주세요.", HttpStatus.BAD_REQUEST),

    /** 요청서의 INVALID_USER_CODE. */
    INVALID_USER_CODE("USERCODE-002", "고유번호 형식이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),

    /** 요청서의 PREFIX_EXHAUSTED. 해당 prefix 의 9999개가 모두 사용/예약 중. */
    PREFIX_EXHAUSTED("USERCODE-003", "해당 이름의 고유번호가 모두 사용 중입니다. 다른 이름을 입력해 주세요.", HttpStatus.CONFLICT),

    /** 요청서의 USER_CODE_ALREADY_ASSIGNED. 앱은 이 코드를 받으면 다음 단계로 넘어간다. */
    USER_CODE_ALREADY_ASSIGNED("USERCODE-004", "이미 고유번호가 확정된 사용자입니다.", HttpStatus.CONFLICT),

    /** 요청서의 HOLD_EXPIRED. */
    HOLD_EXPIRED("USERCODE-005", "고유번호 예약 시간이 지났습니다. 다시 생성해 주세요.", HttpStatus.CONFLICT),

    /** 요청서의 HOLD_MISMATCH. 남의 hold 이거나 화면 번호와 hold 가 어긋난 경우. */
    HOLD_MISMATCH("USERCODE-006", "예약 정보가 일치하지 않습니다. 다시 생성해 주세요.", HttpStatus.CONFLICT),

    /** 요청서의 USER_CODE_TAKEN. hold 와 확정이 경합해 유니크 제약에 걸린 경우. */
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
