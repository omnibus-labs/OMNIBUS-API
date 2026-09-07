package umonaz.omnibus.ad.validator;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.exception.RewardTransactionRequiredException;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationLoader;

/**
 * 전단지를 지울 자격 — 보상형 광고를 실제로 봤는지 — 을 확인하고 그 리워드를 한 번 쓴다.
 *
 * <p>지금까지 서버는 앱이 보낸 {@code rewardedAdCompleted} 를 그대로 믿었다. 그 값은 앱이 만드는 boolean 이라
 * 광고를 보지 않고도 실을 수 있었고, 그러면 전단지 삭제가 사실상 무료였다. 이제는 Google 이 서명해 보낸 SSV
 * 기록(=이 서버가 직접 검증한 사실) 하나당 삭제 한 번만 통과한다.
 *
 * <p>확인과 소비를 한 호출로 묶는다. 나눠 두면 「있는지 보고 → 지우고 → 쓴 것으로 표시한다」 사이에 다른 요청이
 * 같은 리워드를 가져가, 광고 한 번으로 전단지가 둘 지워진다. 소비는 부르는 쪽의 트랜잭션 안에서 일어나므로
 * 뒤이은 삭제가 실패하면 리워드도 함께 되돌아간다.
 *
 * <p><b>{@code omnibus.ad.ssv.required} 기본값은 true 다.</b> 검증을 켜 두는 쪽을 기본으로 삼는 것은, 이
 * 저장소가 {@code application.yml} 을 통째로 버전 관리에서 빼 두어(.gitignore) 어느 환경이 열려 있는지 코드만
 * 봐서는 알 수 없기 때문이다. 기본값이 「닫힘」이면 설정을 빠뜨린 환경이 조용히 열리는 일이 없다.
 * local·dev 에서 AdMob 없이 돌리려면 {@code OMNIBUS_AD_SSV_REQUIRED=false} 를 준다.
 *
 * <p>끈 환경에서도 <b>값이 오면 그대로 검증한다.</b> 스테이징이 Google 테스트 광고로 실제 흐름을 확인할 수
 * 있어야 하고, 「끄면 아무것도 안 본다」로 두면 그 확인이 운영 첫 배포로 미뤄진다.
 *
 * <p>요청의 {@code deleteSource} 가 광고를 띄울 때 지목한 값과 같은지는 <b>보지 않는다</b>(요청서의 「선택」
 * 항목). 통계용 값이라 틀려도 잃을 것이 없고, 리워드는 이미 사용자와 전단지에 묶여 있어 한 번 더 맞춰 봐야
 * 얻는 것이 없다. 반면 막으면 광고를 본 뒤 다른 화면에서 지우려 했다는 이유만으로 리워드를 잃는다.
 */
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

    /**
     * 리워드를 확인하고 한 번 쓴다.
     *
     * @param rewardTransactionId 앱이 보낸 SSV {@code transaction_id}. 없으면 환경 설정에 따라 갈린다
     * @return 소비한 리워드. 검증을 생략한 경우 {@code null}
     * @throws RewardTransactionRequiredException 검증이 필요한데 값이 없는 경우 (AD-005)
     */
    public RewardedAdVerification validateAndConsume(
            final UUID doorAdId, final UUID loginUserId, final String rewardTransactionId, final LocalDateTime now) {

        if (!StringUtils.hasText(rewardTransactionId)) {
            if (ssvRequired) {
                throw new RewardTransactionRequiredException();
            }
            return null;
        }

        final RewardedAdVerification verification =
                rewardedAdVerificationLoader.loadForConsumeByTransactionId(rewardTransactionId.trim());

        return verification.consumeBy(loginUserId, doorAdId, now);
    }
}
