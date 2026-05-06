package umonaz.omnibus.door.exception;

import umonaz.omnibus.exception.BusinessException;

public class DoorInvalidSortTypeException extends BusinessException {

    public DoorInvalidSortTypeException( ) {
        super( DoorErrorCode.DOOR_INVALID_SORT_TYPE );
    }

}
