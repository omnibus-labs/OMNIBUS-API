package umonaz.omnibus.ad;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.facade.RewardedAdSsvFacade;
import umonaz.omnibus.response.ApiEntity;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/admob/rewarded")
public class AdMobSsvController implements AdMobSsvControllerSwagger {

    private final RewardedAdSsvFacade rewardedAdSsvFacade;

    @Override
    @RequestMapping(value = "/ssv", method = RequestMethod.GET)
    public ApiEntity<Void> requestRecordRewardedAdSsv(
            @RequestParam(value = "ad_unit", required = false) String adUnit,
            @RequestParam(value = "reward_amount", required = false) Integer rewardAmount,
            @RequestParam(value = "reward_item", required = false) String rewardItem,
            @RequestParam(value = "timestamp", required = false) Long timestamp,
            @RequestParam(value = "transaction_id", required = false) String transactionId,
            @RequestParam(value = "user_id", required = false) String userId,
            @RequestParam(value = "custom_data", required = false) String customData,
            @RequestParam(value = "signature", required = false) String signature,
            @RequestParam(value = "key_id", required = false) String keyId,
            HttpServletRequest httpRequest) {

        rewardedAdSsvFacade.recordVerification(new RewardedAdSsvCallback(
                adUnit,
                rewardAmount,
                rewardItem,
                timestamp,
                transactionId,
                userId,
                customData,
                httpRequest.getQueryString(),
                signature,
                keyId));

        return ApiEntity.ok();
    }
}
