package umonaz.omnibus.exception;

public class InvalidSortTypeException extends BusinessException {

    public InvalidSortTypeException() {
        super(BusinessErrorCode.INVALID_SORT_TYPE);
    }
}
