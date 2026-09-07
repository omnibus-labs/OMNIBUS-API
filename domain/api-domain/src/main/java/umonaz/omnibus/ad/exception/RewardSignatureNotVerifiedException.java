package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * Google 서명을 신뢰할 수 없는 경우 발생. SSV 콜백 검증 실패와 미검증 기록 사용이 모두 여기로 온다.
 */
public final class RewardSignatureNotVerifiedException extends BusinessException {

    public RewardSignatureNotVerifiedException() {
        super(AdErrorCode.SSV_SIGNATURE_INVALID);
    }
}
