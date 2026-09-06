package umonaz.omnibus.ad.adapter;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationLoader;
import umonaz.omnibus.ad.repository.RewardedAdVerificationRepository;
import umonaz.omnibus.data.annotation.Loader;

@Loader
@RequiredArgsConstructor
public class RewardedAdVerificationJpaLoader implements RewardedAdVerificationLoader {

    private final RewardedAdVerificationRepository rewardedAdVerificationRepository;

    @Override
    public Optional<RewardedAdVerification> loadByTransactionId(final String transactionId) {
        return rewardedAdVerificationRepository.findByTransactionId(transactionId);
    }

    @Override
    public RewardedAdVerification loadForConsumeByTransactionId(final String transactionId) {
        return rewardedAdVerificationRepository
                .lockByTransactionId(transactionId)
                .orElseThrow(RewardTransactionNotFoundException::new);
    }
}
