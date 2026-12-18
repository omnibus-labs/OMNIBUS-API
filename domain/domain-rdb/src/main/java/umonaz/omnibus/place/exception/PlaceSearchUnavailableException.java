package umonaz.omnibus.place.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.place.PlaceErrorCode;

public final class PlaceSearchUnavailableException extends BusinessException {

    public PlaceSearchUnavailableException() {
        super(PlaceErrorCode.SEARCH_UNAVAILABLE);
    }
}
