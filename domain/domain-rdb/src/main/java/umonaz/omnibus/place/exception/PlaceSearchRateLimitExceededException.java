package umonaz.omnibus.place.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.place.PlaceErrorCode;

public final class PlaceSearchRateLimitExceededException extends BusinessException {

    public PlaceSearchRateLimitExceededException() {
        super(PlaceErrorCode.SEARCH_RATE_LIMIT_EXCEEDED);
    }
}
