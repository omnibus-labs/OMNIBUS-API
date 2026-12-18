package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public class OwnerOnlyVisibilityNotAllowedException extends BusinessException {

    public OwnerOnlyVisibilityNotAllowedException() {
        super(PostItErrorCode.OWNER_ONLY_NOT_ENTITLED);
    }

    public OwnerOnlyVisibilityNotAllowedException(final String message) {
        super(PostItErrorCode.OWNER_ONLY_NOT_ENTITLED, message);
    }
}
