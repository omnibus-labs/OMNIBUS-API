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

    /**
     * 차단 관계인 상대의 문에 포스트잇을 붙이려 했다.
     *
     * <p>차단은 어느 쪽이 걸었든 접촉을 끊는다. 내가 차단한 사람의 문에 붙이는 것도, 나를 차단한 사람의
     * 문에 붙이는 것도 같은 코드로 돌려보낸다. 어느 방향인지 알려 주면 「상대가 나를 차단했다」는 사실이
     * 부착 시도 한 번으로 확인되는 통로가 된다. 낙서(DOODLE-004)와 같은 판정·같은 문구다.
     *
     * <p>404 가 아니라 403 이다. 문은 피드·검색에 이미 드러나 있어 존재를 숨겨서 얻을 것이 없고,
     * 404 로 돌려보내면 앱이 「사라진 문」으로 보고 목록을 새로 고친다.
     */
    POSTIT_BLOCKED("postIt-008", "차단한 상대이거나 나를 차단한 상대의 문에는 포스트잇을 붙일 수 없어요.", HttpStatus.FORBIDDEN),

    /**
     * 이미 다른 곳에 쓴 결제 식별자로 포스트잇 유료 권한을 적립하려 했다.
     *
     * <p>「문 주인에게만 공개」 권한과 「추가 작성 1회」 크레딧이 같은 코드를 쓴다. 앱이 받는 뜻이 같다 — 이 결제 정보로는
     * 더 적립할 수 없다. 상품마다 코드를 나누면 앱이 같은 안내를 두 번 매핑하게 된다.
     *
     * <p>같은 사용자가 같은 식별자로 다시 보내는 것은 결제 후 응답을 못 받은 앱의 재시도로 보고
     * 적립 없이 현재 잔여 횟수를 그대로 돌려준다(멱등). 남의 결제 식별자만 여기서 거절한다.
     * 「추가 작성 1회」는 크레딧이 문 하나에 묶이므로 같은 사용자라도 <b>다른 문</b>에 쓴 식별자면 거절한다.
     * 그대로 통과시키면 결제 한 건이 여러 사람·여러 문의 권한이 된다. 노크의 KNOCK-006 과 같은 판정이다.
     */
    PAYMENT_ALREADY_USED("postIt-009", "이미 사용된 결제 정보입니다.", HttpStatus.CONFLICT),

    /**
     * 비인연이 오늘 이 문에 남길 수 있는 포스트잇을 다 썼다 — 무료 1회를 이미 썼고 이 문에 쓸 유료 크레딧도 없다.
     *
     * <p>429 가 아니라 403 이다. 429 는 「잠시 뒤 다시 보내면 된다」는 뜻이라 HTTP 클라이언트·게이트웨이가 알아서 재시도하거나
     * {@code Retry-After} 를 기다린다. 여기서 풀리는 길은 구매이고 기다리면 풀리는 것은 KST 자정뿐이라, 앱이 구매 다이얼로그로
     * 넘어가야 하는 권한 문제로 본다. 같은 성격의 「문 주인에게만 공개」(postIt-005)와 같은 상태 코드다.
     */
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
