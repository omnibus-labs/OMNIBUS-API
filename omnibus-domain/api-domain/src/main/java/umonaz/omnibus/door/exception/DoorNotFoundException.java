package umonaz.omnibus.door.exception;

import umonaz.omnibus.error.ErrorCode;
import umonaz.omnibus.exception.BusinessException;

public final class DoorNotFoundException extends BusinessException{

    public DoorNotFoundException( ) {
        super( DoorErrorCode.DOOR_NOT_FOUND );
    }

}
