package umonaz.omnibus.ad.facade;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.port.in.VerifyRewardedAdSsvService;

@Component
@RequiredArgsConstructor
public class RewardedAdSsvFacade {

    private final VerifyRewardedAdSsvService verifyRewardedAdSsvService;

    public Optional<RewardedAdVerification> recordVerification(final RewardedAdSsvCallback callback) {
        return verifyRewardedAdSsvService.verifyAndRecord(callback);
    }
}
