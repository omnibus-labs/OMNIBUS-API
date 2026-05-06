package umonaz.omnibus.interior.exception;

import umonaz.omnibus.exception.BusinessException;

public class InteriorInvalidTypeException extends BusinessException {

    public InteriorInvalidTypeException(){
        super( InteriorErrorCode.INTERIOR_INVALID_TYPE );
    }
}