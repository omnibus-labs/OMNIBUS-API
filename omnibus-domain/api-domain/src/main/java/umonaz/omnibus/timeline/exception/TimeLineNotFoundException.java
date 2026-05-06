package umonaz.omnibus.timeline.exception;

import umonaz.omnibus.exception.BusinessException;

public final class TimeLineNotFoundException extends BusinessException{

    public TimeLineNotFoundException( ) {
        super( TimeLineErrorCode.TIME_LINE_NOT_FOUND );
    }

}
