package umonaz.omnibus.ad.port.in;

import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public interface VerifyRewardedAdSsvService {

    /**
     * Google SSV 콜백을 검증해 기록한다.
     *
     * @return 새로 저장했거나 이미 저장돼 있던 기록
     */
    public RewardedAdVerification verifyAndRecord(final RewardedAdSsvCallback callback);
}
