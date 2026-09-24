package umonaz.omnibus.ad.facade;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.port.in.VerifyRewardedAdSsvService;

/**
 * AdMob SSV 콜백 처리 창구.
 *
 * <p>전단지 파사드({@link DoorAdFacade})와 나눈 것은 부르는 쪽이 다르기 때문이다. 이쪽은 Google 서버가
 * 인증 없이 부르고, 저쪽은 로그인한 앱이 부른다. 같은 자리에 두면 「JWT 가 없어도 되는 메서드」와
 * 「반드시 있어야 하는 메서드」가 섞인다.
 */
@Component
@RequiredArgsConstructor
public class RewardedAdSsvFacade {

    private final VerifyRewardedAdSsvService verifyRewardedAdSsvService;

    public Optional<RewardedAdVerification> recordVerification(final RewardedAdSsvCallback callback) {
        return verifyRewardedAdSsvService.verifyAndRecord(callback);
    }
}
