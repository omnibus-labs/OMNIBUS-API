package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public final class PostItBlockedException extends BusinessException {

    public PostItBlockedException() {
        super(PostItErrorCode.POSTIT_BLOCKED);
    }
}
