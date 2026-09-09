package umonaz.omnibus.api.ad.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

/**
 * 전단지 삭제 요청 본문.
 *
 * @param deleteSource 어느 화면에서 지웠는지 (MY_DOOR / FEED). 통계용이라 없어도 삭제는 진행된다
 * @param rewardTransactionId 지목할 SSV {@code transaction_id}. 앱은 이 값을 알 수 없어 보내지 않는다
 * @param rewardedAdCompleted 앱이 보내던 시청 완료 신고. 더 이상 삭제 가부를 가르지 않는다
 */
@Schema(description = "전단지 삭제 요청")
public record DoorAdDeleteRequest(
        @Schema(
                        description = "삭제 경로",
                        example = "FEED",
                        allowableValues = {"MY_DOOR", "FEED"})
                String deleteSource,
        @Schema(
                        description = "지목할 보상형 광고 SSV 의 transaction_id."
                                + " **앱은 이 값을 보내지 않는다.** AdMob 은 transaction_id 를 서버 SSV 콜백으로만 보내며"
                                + " 클라이언트 SDK(onUserEarnedReward)에는 내려주지 않기 때문이다."
                                + " 비우면 서버가 로그인 사용자와 대상 전단지로 쓸 수 있는 리워드를 찾아 소비한다."
                                + " 서버 점검·테스트가 특정 리워드를 지목할 때만 채운다.",
                        example = "google-ssv-transaction-id-string")
                @Size(max = RewardedAdVerification.MAX_TRANSACTION_ID_LENGTH, message = "보상형 광고 시청 기록 식별자가 너무 깁니다.")
                String rewardTransactionId,
        @Schema(
                        description = "[deprecated] 보상형 광고 시청 완료 여부."
                                + " SSV 도입 후 삭제 가부를 가르지 않으며 저장하지도 않는다."
                                + " 이 필드를 아직 보내는 앱 빌드가 전환 기간 동안 그대로 동작하도록 받기만 한다.",
                        example = "true",
                        deprecated = true)
                @Deprecated
                Boolean rewardedAdCompleted) {

    public DoorAdDeleteCommand toCommand() {
        return DoorAdDeleteCommand.of(deleteSource, rewardTransactionId, rewardedAdCompleted);
    }
}
