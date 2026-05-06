package umonaz.omnibus.decoration.exception;

import umonaz.omnibus.exception.BusinessException;

public class DoorDecorationInvalidTypeException extends BusinessException {

    public DoorDecorationInvalidTypeException( ) {
        super( DoorDecorationErrorCode.DOOR_DECORATION_INVALID_TYPE );
    }

}
