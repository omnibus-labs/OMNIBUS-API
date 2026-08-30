package umonaz.omnibus.room;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum RoomErrorCode implements ErrorCode {
    ROOM_NOT_FOUND("ROOM-001", "해당 문을 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    NOT_SUPPORTED_VISIT_PERMISSION("ROOM-002", "지원하지 않는 방문 권한입니다.", HttpStatus.BAD_REQUEST),

    /**
     * 입장이 막힌 사유. 코드가 {@code ROOM-00N} 이 아니라 상수명 그대로인 것은, 입장 판정 조회
     * ({@code GET /api/rooms/{targetUserId}/entry-eligibility}) 가 내려주는 {@code reasonCode} 와
     * 같은 값이어야 하기 때문이다. 앱은 두 응답에서 같은 문구를 골라야 하는데 값이 갈리면 분기를 두 벌 갖게 된다.
     */
    FORBIDDEN_NOT_INYEON("FORBIDDEN_NOT_INYEON", "인연에게만 열려 있는 방입니다.", HttpStatus.FORBIDDEN),
    FORBIDDEN_PRIVATE("FORBIDDEN_PRIVATE", "주인만 볼 수 있는 방입니다.", HttpStatus.FORBIDDEN);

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
