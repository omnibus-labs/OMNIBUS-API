package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 비인연 사용자가 유료 권한 없이 「문 주인에게만 공개」(visibleToPublic=false)로 포스트잇을 작성하려 할 때 발생.
 */
public class OwnerOnlyVisibilityNotAllowedException extends BusinessException {

    public OwnerOnlyVisibilityNotAllowedException() {
        super(PostItErrorCode.OWNER_ONLY_NOT_ENTITLED);
    }

    public OwnerOnlyVisibilityNotAllowedException(final String message) {
        super(PostItErrorCode.OWNER_ONLY_NOT_ENTITLED, message);
    }
}
