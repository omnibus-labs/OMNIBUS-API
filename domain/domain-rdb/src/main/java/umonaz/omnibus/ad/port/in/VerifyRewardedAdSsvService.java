package umonaz.omnibus.ad.port.in;

import java.util.Optional;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public interface VerifyRewardedAdSsvService {

    public Optional<RewardedAdVerification> verifyAndRecord(final RewardedAdSsvCallback callback);
}
