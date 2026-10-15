package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

/** 해당 prefix 의 suffix 1~9999 가 모두 사용/예약 중인 경우. */
public final class PrefixExhaustedException extends BusinessException {

    public PrefixExhaustedException() {
        super(UserCodeErrorCode.PREFIX_EXHAUSTED);
    }
}
