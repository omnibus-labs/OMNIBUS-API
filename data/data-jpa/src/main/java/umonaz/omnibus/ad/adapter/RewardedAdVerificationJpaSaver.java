package umonaz.omnibus.ad.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationSaver;
import umonaz.omnibus.ad.repository.RewardedAdVerificationRepository;
import umonaz.omnibus.data.annotation.Saver;

@Saver
@RequiredArgsConstructor
public class RewardedAdVerificationJpaSaver implements RewardedAdVerificationSaver {

    private final RewardedAdVerificationRepository rewardedAdVerificationRepository;

    @Override
    public RewardedAdVerification execute(final RewardedAdVerification rewardedAdVerification) {
        return rewardedAdVerificationRepository.save(rewardedAdVerification);
    }
}
