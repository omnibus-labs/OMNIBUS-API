package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public class DoorAdNotFoundException extends BusinessException {

    public DoorAdNotFoundException() {
        super(AdErrorCode.NOT_FOUND_DOOR_AD);
    }
}
