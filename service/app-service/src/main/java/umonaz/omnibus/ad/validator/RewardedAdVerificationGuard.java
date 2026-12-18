package umonaz.omnibus.ad.validator;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationLoader;

@Component
public class RewardedAdVerificationGuard {

    private final RewardedAdVerificationLoader rewardedAdVerificationLoader;
    private final boolean ssvRequired;

    public RewardedAdVerificationGuard(
            final RewardedAdVerificationLoader rewardedAdVerificationLoader,
            @Value("${omnibus.ad.ssv.required:true}") final boolean ssvRequired) {
        this.rewardedAdVerificationLoader = rewardedAdVerificationLoader;
        this.ssvRequired = ssvRequired;
    }

    public RewardedAdVerification validateAndConsume(
            final UUID loginUserId,
            final RewardPurchaseType purchaseType,
            final UUID context,
            final LocalDateTime now) {
        return validateAndConsume(loginUserId, purchaseType, context, null, now);
    }

    public RewardedAdVerification validateAndConsume(
            final UUID loginUserId,
            final RewardPurchaseType purchaseType,
            final UUID context,
            final String rewardTransactionId,
            final LocalDateTime now) {

        if (StringUtils.hasText(rewardTransactionId)) {
            return rewardedAdVerificationLoader
                    .loadForConsumeByTransactionId(rewardTransactionId.trim())
                    .consumeBy(loginUserId, purchaseType, context, now);
        }

        final Optional<RewardedAdVerification> reward =
                rewardedAdVerificationLoader.findForConsume(loginUserId, purchaseType, context);

        if (reward.isEmpty()) {
            if (ssvRequired) {
                throw new RewardTransactionNotFoundException();
            }
            return null;
        }

        return reward.get().consumeBy(loginUserId, purchaseType, context, now);
    }
}
