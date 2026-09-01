package umonaz.omnibus.doodle.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoodleErrorCode implements ErrorCode {

    // DOODLE-001(낙서 단건 조회 실패)·DOODLE-002(낙서 삭제 실패)는 낙서를 스트로크 단위로 다루던 시절의
    // 코드다. 낙서가 문당 PNG 한 장이 되면서 단건이라는 개념이 사라져 함께 걷어 냈다.
    // 번호는 재사용하지 않는다. 예전 코드를 특별 취급하는 클라이언트가 남아 있으면 조용히 오작동한다.

    /**
     * 올라온 파일이 낙서로 쓸 수 있는 PNG 가 아니다.
     *
     * <p>확장자·Content-Type 이 아니라 파일 앞머리 8 바이트(PNG 시그니처)로 판정한다. 두 값은 클라이언트가
     * 말하는 대로 믿는 값이라, 그것만 보고 통과시키면 무엇이든 낙서 자리에 올릴 수 있다.
     *
     * <p>크기 초과도 같은 코드로 돌려보낸다. 앱이 두 경우에 하는 일이 「다시 합성해서 올린다」로 같고,
     * 권장 크기(500×833) PNG 가 상한을 넘는 것은 클라이언트 export 설정이 어긋났다는 뜻이라 사용자가
     * 고칠 수 있는 구분이 아니다.
     *
     * <p>권장 비율(3:5)에서 벗어난 PNG 는 이 코드로 돌려보내지 않는다. 서버가 픽셀 크기를 재지 않기
     * 때문이며, 어긋난 비율은 저장에 성공하고 문 위에서 일그러져 보인다. 판정을 서버로 옮기게 되면
     * 이 코드의 뜻을 넓히지 말고 새 코드를 붙인다.
     */
    DOODLE_INVALID_IMAGE("DOODLE-003", "낙서 이미지는 512KB 이하의 PNG 여야 해요.", HttpStatus.BAD_REQUEST),

    /**
     * 차단 관계인 상대의 문에 낙서하려 했다.
     *
     * <p>차단은 어느 쪽이 걸었든 접촉을 끊는다. 내가 차단한 사람의 문에 그리는 것도, 나를 차단한 사람의
     * 문에 그리는 것도 같은 코드로 돌려보낸다. 어느 방향인지 알려 주면 「상대가 나를 차단했다」는 사실이
     * 낙서 시도 한 번으로 확인되는 통로가 된다.
     *
     * <p>404 가 아니라 403 이다. 문은 피드·검색에 이미 드러나 있어 존재를 숨겨서 얻을 것이 없고,
     * 404 로 돌려보내면 앱이 「사라진 문」으로 보고 목록을 새로 고친다.
     */
    DOODLE_BLOCKED("DOODLE-004", "차단한 상대이거나 나를 차단한 상대의 문에는 낙서할 수 없어요.", HttpStatus.FORBIDDEN);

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
