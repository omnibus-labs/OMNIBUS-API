package umonaz.omnibus.ad.port.out;

import java.util.Optional;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public interface RewardedAdVerificationLoader {

    /**
     * 이미 받아 둔 콜백인지 확인한다. 같은 콜백이 두 번 도착해도 기록을 하나만 남기기 위한 조회다.
     *
     * <p>잠그지 않는다. 콜백 처리는 새 행을 넣거나 아무것도 하지 않거나 둘 중 하나이고, 동시에 도착해 둘 다
     * 「없음」을 본 경우는 {@code uk_reward_verification_transaction} 이 막는다.
     */
    public Optional<RewardedAdVerification> loadByTransactionId(final String transactionId);

    /**
     * 소비 대상 리워드 한 건. 없으면 {@code AD-006}.
     *
     * <p>행을 잠그고 읽는다. 같은 사용자의 삭제 요청이 겹칠 때 두 요청이 같은 행을 「아직 안 씀」으로 보고
     * 각각 통과하면, 리워드 하나로 전단지가 둘 지워진다.
     */
    public RewardedAdVerification loadForConsumeByTransactionId(final String transactionId);
}
