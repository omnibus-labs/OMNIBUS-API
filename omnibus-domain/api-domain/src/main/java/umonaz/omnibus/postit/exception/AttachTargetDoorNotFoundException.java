package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public class AttachTargetDoorNotFoundException extends BusinessException {

    public AttachTargetDoorNotFoundException(final String message) {
        super(PostItErrorCode.ATTACH_TARGET_DOOR_NOT_FOUND, message);
    }

    public AttachTargetDoorNotFoundException() {
        super(PostItErrorCode.ATTACH_TARGET_DOOR_NOT_FOUND);
    }
}
