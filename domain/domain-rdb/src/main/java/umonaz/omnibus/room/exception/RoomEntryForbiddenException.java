package umonaz.omnibus.room.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

public final class RoomEntryForbiddenException extends BusinessException {

    public RoomEntryForbiddenException(final VisitPermission visitPermission) {
        super(visitPermission.getDeniedErrorCode());
    }
}
