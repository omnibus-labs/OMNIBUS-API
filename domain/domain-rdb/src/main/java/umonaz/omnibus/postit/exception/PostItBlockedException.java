package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 차단 관계인 상대의 문에 포스트잇을 붙이려 할 때 발생.
 */
public final class PostItBlockedException extends BusinessException {

    public PostItBlockedException() {
        super(PostItErrorCode.POSTIT_BLOCKED);
    }
}
