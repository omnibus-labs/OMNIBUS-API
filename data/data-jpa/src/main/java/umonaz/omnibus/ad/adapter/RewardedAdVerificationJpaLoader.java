package umonaz.omnibus.ad.adapter;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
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

    @Override
    public Optional<RewardedAdVerification> findForConsumeByDoorAd(final UUID loginUserId, final UUID doorAdId) {
        return rewardedAdVerificationRepository
                .lockUnconsumedByDoorAd(loginUserId, doorAdId, PageRequest.of(0, 1))
                .stream()
                .findFirst();
    }
}
