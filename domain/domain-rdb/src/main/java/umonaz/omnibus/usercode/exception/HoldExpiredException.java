package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

/** hold 가 TTL 만료로 사라진 뒤 확정을 시도한 경우. */
public final class HoldExpiredException extends BusinessException {

    public HoldExpiredException() {
        super(UserCodeErrorCode.HOLD_EXPIRED);
    }
}
