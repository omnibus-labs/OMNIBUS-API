package umonaz.omnibus.doodle.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoodleErrorCode implements ErrorCode {
    DOODLE_NOT_FOUND("DOODLE-001", "해당 낙서를 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    DOODLE_DELETE_FAILED("DOODLE-002", "낙서를 지우는 도중 오류가 발생했어요.", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 올라온 파일이 낙서로 쓸 수 있는 PNG 가 아니다.
     *
     * <p>확장자·Content-Type 이 아니라 파일 앞머리 8 바이트(PNG 시그니처)로 판정한다. 두 값은 클라이언트가
     * 말하는 대로 믿는 값이라, 그것만 보고 통과시키면 무엇이든 낙서 자리에 올릴 수 있다.
     *
     * <p>크기 초과도 같은 코드로 돌려보낸다. 앱이 두 경우에 하는 일이 「다시 합성해서 올린다」로 같고,
     * 500×500 PNG 가 상한을 넘는 것은 클라이언트 export 설정이 어긋났다는 뜻이라 사용자가 고칠 수 있는
     * 구분이 아니다.
     */
    DOODLE_INVALID_IMAGE("DOODLE-003", "낙서 이미지는 512KB 이하의 PNG 여야 해요.", HttpStatus.BAD_REQUEST);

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
