package umonaz.omnibus.ad.port.in;

import java.util.Optional;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public interface VerifyRewardedAdSsvService {

    /**
     * Google SSV 콜백을 검증해 기록한다.
     *
     * @return 새로 저장했거나 이미 저장돼 있던 기록. 서명 검증에 실패하면 비어 있다
     */
    public Optional<RewardedAdVerification> verifyAndRecord(final RewardedAdSsvCallback callback);
}
