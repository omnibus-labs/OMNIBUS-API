package umonaz.omnibus.ad.adapter;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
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

    /**
     * 대상을 기능이 쓰는 칸에만 실어 보낸다.
     *
     * <p>어느 칸에 묶이는지는 {@link RewardPurchaseType} 이 알고 있고, 여기서는 그 답에 따라 파라미터를 채운다.
     * 쓰지 않는 칸에 {@code null} 을 넣으면 조회가 그 조건을 통째로 건너뛴다 — 저장된 행에서도 그 칸은
     * {@code NULL} 이라 {@code = NULL} 로는 어느 행에도 닿지 않는다.
     */
    @Override
    public Optional<RewardedAdVerification> findForConsume(
            final UUID loginUserId, final RewardPurchaseType purchaseType, final UUID context) {
        return rewardedAdVerificationRepository
                .lockUnconsumedByClaim(
                        loginUserId,
                        purchaseType,
                        purchaseType.bindsToDoorAd() ? context : null,
                        purchaseType.bindsToTargetUser() ? context : null,
                        PageRequest.of(0, 1))
                .stream()
                .findFirst();
    }
}
