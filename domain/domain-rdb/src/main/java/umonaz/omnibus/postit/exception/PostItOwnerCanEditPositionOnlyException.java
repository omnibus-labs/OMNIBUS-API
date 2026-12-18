package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public class PostItOwnerCanEditPositionOnlyException extends BusinessException {

    public PostItOwnerCanEditPositionOnlyException() {
        super(PostItErrorCode.OWNER_CAN_EDIT_POSITION_ONLY);
    }
}
