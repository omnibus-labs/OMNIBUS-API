package umonaz.omnibus.door.exception;

import umonaz.omnibus.exception.BusinessException;

public class DoorNotCreatedException extends BusinessException {

    public DoorNotCreatedException( ) {
        super( DoorErrorCode.DOOR_NOT_CREATED );
    }

}
