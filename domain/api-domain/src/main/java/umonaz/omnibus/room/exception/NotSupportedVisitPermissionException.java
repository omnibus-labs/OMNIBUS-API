package umonaz.omnibus.room.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.room.RoomErrorCode;

/**
 * 정의되지 않은 방문 권한 값이 들어왔을 때 발생하는 예외.
 */
public final class NotSupportedVisitPermissionException extends BusinessException {

    public NotSupportedVisitPermissionException() {
        super(RoomErrorCode.NOT_SUPPORTED_VISIT_PERMISSION);
    }
}
