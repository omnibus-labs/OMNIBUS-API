package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 작성자가 자기 포스트잇의 위치를 옮기려 할 때.
 *
 * <p>위치는 붙일 때 한 번 정해지고, 그 뒤로는 문 주인만 옮길 수 있다. 남의 문에 붙인 사람이 나중에 자리를
 * 바꿀 수 있으면 문 주인이 정리해 둔 배치가 그 사람 마음대로 흐트러진다.
 *
 * <p>「없음」(postIt-001)이 아니라 403 으로 돌려준다. 작성자는 그 포스트잇이 존재한다는 사실을 이미 알고
 * 있으므로 숨길 것이 없고, 클라이언트가 「내 것이 아니다」와 「이 필드는 못 고친다」를 구분해야 한다.
 */
public class PostItPositionEditForbiddenException extends BusinessException {

    public PostItPositionEditForbiddenException() {
        super(PostItErrorCode.POSITION_EDIT_FORBIDDEN);
    }
}
