package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public class AttachOwnDoorForBiddenException extends BusinessException{

    public AttachOwnDoorForBiddenException() {
        super( PostitErrorCode.ATTACH_OWN_DOOR_FORBIDDEN );
    }

    public AttachOwnDoorForBiddenException( final String message ) {
        super( PostitErrorCode.ATTACH_OWN_DOOR_FORBIDDEN , message );
    }

}
