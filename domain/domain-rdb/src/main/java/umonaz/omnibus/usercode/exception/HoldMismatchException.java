package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

/** hold 소유자나 대상 번호가 요청과 어긋난 경우. */
public final class HoldMismatchException extends BusinessException {

    public HoldMismatchException() {
        super(UserCodeErrorCode.HOLD_MISMATCH);
    }
}
