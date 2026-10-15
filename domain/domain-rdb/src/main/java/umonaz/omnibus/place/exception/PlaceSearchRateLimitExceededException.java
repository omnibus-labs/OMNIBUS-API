package umonaz.omnibus.place.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.place.PlaceErrorCode;

/** 빈소 위치 검색을 정해진 시간 안에 너무 많이 부른 경우 발생하는 예외. */
public final class PlaceSearchRateLimitExceededException extends BusinessException {

    public PlaceSearchRateLimitExceededException() {
        super(PlaceErrorCode.SEARCH_RATE_LIMIT_EXCEEDED);
    }
}
