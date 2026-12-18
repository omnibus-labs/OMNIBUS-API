package umonaz.omnibus.room.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.room.RoomErrorCode;

public final class NotSupportedVisitPermissionException extends BusinessException {

    public NotSupportedVisitPermissionException() {
        super(RoomErrorCode.NOT_SUPPORTED_VISIT_PERMISSION);
    }
}
