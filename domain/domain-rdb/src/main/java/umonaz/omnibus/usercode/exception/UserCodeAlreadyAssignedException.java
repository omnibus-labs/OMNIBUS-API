package umonaz.omnibus.usercode.exception;

import umonaz.omnibus.exception.BusinessException;

/** 이미 고유번호가 확정된 사용자가 미리보기·확정을 요청한 경우. */
public final class UserCodeAlreadyAssignedException extends BusinessException {

    public UserCodeAlreadyAssignedException() {
        super(UserCodeErrorCode.USER_CODE_ALREADY_ASSIGNED);
    }
}
