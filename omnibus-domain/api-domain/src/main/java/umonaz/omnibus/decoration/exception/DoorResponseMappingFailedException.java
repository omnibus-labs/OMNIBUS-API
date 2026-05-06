package umonaz.omnibus.decoration.exception;

import umonaz.omnibus.exception.BusinessException;

public class DoorResponseMappingFailedException extends BusinessException {

    public DoorResponseMappingFailedException( ) {
        super( DoorDecorationErrorCode.DOOR_DECORATION_RESPONSE_MAPPING_FAILED );
    }

}
