package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public class DoorAdAlreadyDeletedException extends BusinessException {

    public DoorAdAlreadyDeletedException() {
        super(AdErrorCode.DOOR_AD_ALREADY_DELETED);
    }
}
