package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public class PostItNotFoundException extends BusinessException {

    public PostItNotFoundException(final String message) {
        super(PostItErrorCode.NOT_FOUND_POSTIT, message);
    }
}
