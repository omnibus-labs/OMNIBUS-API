package umonaz.omnibus.room.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.room.RoomErrorCode;

/**
 * 문을 찾지 못할 때, 발생하는 예외
 */
public final class RoomNotFoundException extends BusinessException{

    public RoomNotFoundException(final String message) {
        super(RoomErrorCode.ROOM_NOT_FOUND, message);
    }

}
