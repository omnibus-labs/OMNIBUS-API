package umonaz.omnibus.ad.port.out;

import java.util.Optional;
import java.util.UUID;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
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

    /**
     * 이 사용자가 이 기능을 이 대상에 쓰려고 받아 둔, 아직 쓰지 않은 리워드.
     *
     * <p>앱은 {@code transaction_id} 를 알 수 없다. Google 은 그 값을 서버 콜백으로만 보내고 클라이언트 SDK 에는
     * 내려주지 않는다. 그래서 앱이 아는 값 — 로그인 사용자와 무엇을 어디에 쓸 것인지 — 으로 찾는다. 모두 광고를
     * 띄울 때 앱이 SSV 옵션에 넣어 둔 것이라, 「이 리워드가 이 사람의 이 몫인가」는 그대로 성립한다.
     *
     * <p>비어 있는 경우가 정상 흐름에 있다. Google 콜백이 앱의 요청보다 늦으면 그 사이가 이 상태다. 그래서
     * 없음을 예외가 아니라 {@link Optional} 로 돌려준다 — 검증을 끈 환경에서는 없어도 진행되어야 하고, 켠
     * 환경에서만 {@code AD-006} 이 된다. 그 판단은 부르는 쪽의 몫이다.
     *
     * @param purchaseType 무엇을 사려던 리워드인가
     * @param context 그 기능이 묶이는 대상. 전단지 삭제는 전단지 id, 포스트잇 추가 작성·노크·낙서는 상대
     *     사용자 id, 대상이 없는 기능(「문 주인에게만 공개」·유료 지우개)은 {@code null}
     */
    public Optional<RewardedAdVerification> findForConsume(
            final UUID loginUserId, final RewardPurchaseType purchaseType, final UUID context);
}
