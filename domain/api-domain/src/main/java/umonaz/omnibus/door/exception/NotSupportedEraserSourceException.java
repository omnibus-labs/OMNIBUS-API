package umonaz.omnibus.door.exception;

import umonaz.omnibus.exception.BusinessException;

public final class NotSupportedEraserSourceException extends BusinessException {

    public NotSupportedEraserSourceException() {
        super(DoorErrorCode.DOOR_INVALID_ERASER_SOURCE);
    }
}
