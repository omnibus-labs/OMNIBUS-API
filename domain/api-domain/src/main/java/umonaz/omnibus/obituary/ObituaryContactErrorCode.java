package umonaz.omnibus.obituary;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

/**
 * 부고 연락처(설정 &gt; 주소록) 에러 코드.
 *
 * <p>001~003(이름 누락, phoneNumber·userCode 동시/미전송, 전화번호 형식)은 별도 코드를 두지 않는다. 요청 형태만 보고 판정할 수 있어
 * 요청 DTO 의 Bean Validation 이 컨트롤러에 닿기 전에 400 으로 막는다. 도메인이 다시 검사하면 같은 규칙이 두 곳에 남는다.
 *
 * <p>고유번호에 해당하는 회원이 없는 경우도 새 코드를 파지 않고 {@code USER-003} 을 쓴다. 사유가 다른 조회 API 와 같기 때문이다.
 */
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
