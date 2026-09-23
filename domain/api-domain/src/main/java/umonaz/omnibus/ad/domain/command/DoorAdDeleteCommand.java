package umonaz.omnibus.ad.domain.command;

import java.util.Objects;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.exception.InvalidDeleteSourceException;

/**
 * 전단지 삭제 요청.
 *
 * @param deleteSource 어느 화면에서 지웠는지. 통계용이라 없어도 삭제는 진행된다
 * @param rewardTransactionId 지목할 보상형 광고 SSV 의 {@code transaction_id}. <b>앱은 이 값을 알 수 없어 보내지
 *     않는다</b> — Google 이 서버 콜백으로만 주는 값이다. 비어 있으면 서버가 로그인 사용자와 대상 전단지로
 *     리워드를 찾고, 쓸 것이 없으면 AD-006 이다. 서버 점검·테스트가 특정 리워드를 지목할 때만 채운다
 * @param rewardedAdCompleted 앱이 보내던 시청 완료 신고. <b>더 이상 삭제 가부를 가르지 않는다.</b>
 *     앱이 만드는 boolean 이라 광고를 보지 않고도 true 를 실을 수 있었고, 그래서 SSV 로 바뀌었다.
 *     받되 무시하는 것은 이 필드를 아직 보내는 앱 빌드가 전환 기간 동안 그대로 동작하게 하기 위해서다
 */
public record DoorAdDeleteCommand(DeleteSource deleteSource, String rewardTransactionId, Boolean rewardedAdCompleted) {

    public static DoorAdDeleteCommand empty() {
        return new DoorAdDeleteCommand(null, null, null);
    }

    /**
     * 문자열 deleteSource 를 열거형으로 바꾼다. 비어 있으면 값 없음으로 둔다.
     *
     * <p>모르는 값은 조용히 버리지 않고 400 으로 돌려준다. 통계용 필드라 무시해도 삭제는 되지만, 앱이 오타를
     * 계속 보내도 아무도 모른 채 기록만 비어 가는 편이 더 나쁘다.
     */
    public static DoorAdDeleteCommand of(
            final String deleteSource, final String rewardTransactionId, final Boolean rewardedAdCompleted) {
        if (Objects.isNull(deleteSource) || deleteSource.isBlank()) {
            return new DoorAdDeleteCommand(null, rewardTransactionId, rewardedAdCompleted);
        }
        try {
            return new DoorAdDeleteCommand(
                    DeleteSource.valueOf(deleteSource.trim().toUpperCase()), rewardTransactionId, rewardedAdCompleted);
        } catch (IllegalArgumentException e) {
            throw new InvalidDeleteSourceException(deleteSource);
        }
    }
}
