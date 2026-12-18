package umonaz.omnibus.ad.domain.command;

import java.util.Objects;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public record RewardedAdSsvCallback(
        String adUnitId,
        Integer rewardAmount,
        String rewardItem,
        Long timestamp,
        String transactionId,
        String userId,
        String customData,
        String rawQueryString,
        String signature,
        String keyId) {

    public RewardedAdCustomData parsedCustomData() {
        return RewardedAdCustomData.parse(customData);
    }

    public String truncatedCustomData() {
        if (Objects.isNull(customData)) {
            return null;
        }
        return customData.length() <= RewardedAdVerification.MAX_CUSTOM_DATA_LENGTH
                ? customData
                : customData.substring(0, RewardedAdVerification.MAX_CUSTOM_DATA_LENGTH);
    }
}
