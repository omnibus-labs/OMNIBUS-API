package umonaz.omnibus.api.ad.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

/**
 * 전단지 삭제 요청 본문.
 *
 * @param deleteSource 어느 화면에서 지웠는지 (MY_DOOR / FEED). 통계용이라 없어도 삭제는 진행된다
 * @param rewardTransactionId 보상형 광고 SSV 의 {@code transaction_id}. 「광고를 봤다」의 증거다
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
                        description = "보상형 광고 SSV 의 transaction_id."
                                + " Google 이 SSV 콜백으로 보내 준 값이며, 앱은 onUserEarnedReward 에서 받은 값을 그대로 넣는다."
                                + " 서버 설정(omnibus.ad.ssv.required)이 켜져 있으면 필수이고, 없으면 AD-005(400) 다.",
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
