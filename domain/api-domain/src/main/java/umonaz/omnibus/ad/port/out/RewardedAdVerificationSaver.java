package umonaz.omnibus.ad.port.out;

import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public interface RewardedAdVerificationSaver {

    public RewardedAdVerification execute(final RewardedAdVerification rewardedAdVerification);
}
