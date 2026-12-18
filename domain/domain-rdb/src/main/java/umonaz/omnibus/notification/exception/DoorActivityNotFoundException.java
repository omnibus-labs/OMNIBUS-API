package umonaz.omnibus.notification.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.notification.NotificationErrorCode;

public final class DoorActivityNotFoundException extends BusinessException {

    public DoorActivityNotFoundException() {
        super(NotificationErrorCode.DOOR_ACTIVITY_NOT_FOUND);
    }
}
