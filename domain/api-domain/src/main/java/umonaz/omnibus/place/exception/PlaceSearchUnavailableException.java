package umonaz.omnibus.place.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.place.PlaceErrorCode;

/** 빈소 위치 검색에 쓰는 외부 지도 API 를 부를 수 없을 때 발생하는 예외. */
public final class PlaceSearchUnavailableException extends BusinessException {

    public PlaceSearchUnavailableException() {
        super(PlaceErrorCode.SEARCH_UNAVAILABLE);
    }
}
