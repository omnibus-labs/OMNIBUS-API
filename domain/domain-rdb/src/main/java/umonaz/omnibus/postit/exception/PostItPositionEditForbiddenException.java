package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public class PostItPositionEditForbiddenException extends BusinessException {

    public PostItPositionEditForbiddenException() {
        super(PostItErrorCode.POSITION_EDIT_FORBIDDEN);
    }
}
