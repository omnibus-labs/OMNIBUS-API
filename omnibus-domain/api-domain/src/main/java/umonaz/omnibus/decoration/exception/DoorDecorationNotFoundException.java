package umonaz.omnibus.decoration.exception;

import umonaz.omnibus.exception.BusinessException;

public final class DoorDecorationNotFoundException extends BusinessException{

    public DoorDecorationNotFoundException( ) {
        super( DoorDecorationErrorCode.DOOR_DECORATION_NOT_FOUND);
    }

}
