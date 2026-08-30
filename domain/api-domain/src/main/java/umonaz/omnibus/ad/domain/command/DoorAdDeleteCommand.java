package umonaz.omnibus.ad.domain.command;

import java.util.Objects;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.exception.InvalidDeleteSourceException;

/**
 * 전단지 삭제 요청. 본문 전체가 선택이라 값이 하나도 없을 수 있다.
 *
 * @param deleteSource 어느 화면에서 지웠는지. 통계용이라 없어도 삭제는 진행된다
 * @param rewardedAdCompleted 보상형 광고 시청 완료 여부. 1차는 클라이언트 신고를 그대로 기록만 한다.
 *     서버가 검증할 수단(AdMob SSV)이 없어 이 값으로 삭제를 막으면 광고를 실제로 본 사용자까지 막힌다.
 *     SSV 를 붙이면 rewardToken 검증이 이 자리를 대신한다
 */
public record DoorAdDeleteCommand(DeleteSource deleteSource, Boolean rewardedAdCompleted) {

    public static DoorAdDeleteCommand empty() {
        return new DoorAdDeleteCommand(null, null);
    }

    /**
     * 문자열 deleteSource 를 열거형으로 바꾼다. 비어 있으면 값 없음으로 둔다.
     *
     * <p>모르는 값은 조용히 버리지 않고 400 으로 돌려준다. 통계용 필드라 무시해도 삭제는 되지만, 앱이 오타를
     * 계속 보내도 아무도 모른 채 기록만 비어 가는 편이 더 나쁘다.
     */
    public static DoorAdDeleteCommand of(final String deleteSource, final Boolean rewardedAdCompleted) {
        if (Objects.isNull(deleteSource) || deleteSource.isBlank()) {
            return new DoorAdDeleteCommand(null, rewardedAdCompleted);
        }
        try {
            return new DoorAdDeleteCommand(
                    DeleteSource.valueOf(deleteSource.trim().toUpperCase()), rewardedAdCompleted);
        } catch (IllegalArgumentException e) {
            throw new InvalidDeleteSourceException(deleteSource);
        }
    }
}
