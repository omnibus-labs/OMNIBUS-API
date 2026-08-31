package umonaz.omnibus.door.exception;

import umonaz.omnibus.exception.BusinessException;

public final class InsufficientFreeEraserException extends BusinessException {

    public InsufficientFreeEraserException() {
        super(DoorErrorCode.DOOR_INSUFFICIENT_FREE_ERASER);
    }
}
