package umonaz.omnibus.ad.port.out;

import java.util.Optional;
import java.util.UUID;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public interface RewardedAdVerificationLoader {

    public Optional<RewardedAdVerification> loadByTransactionId(final String transactionId);

    public RewardedAdVerification loadForConsumeByTransactionId(final String transactionId);

    public Optional<RewardedAdVerification> findForConsume(
            final UUID loginUserId, final RewardPurchaseType purchaseType, final UUID context);
}
