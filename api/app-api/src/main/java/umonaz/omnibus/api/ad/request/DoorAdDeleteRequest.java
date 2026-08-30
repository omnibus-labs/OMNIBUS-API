package umonaz.omnibus.api.ad.request;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;

/**
 * 전단지 삭제 요청 본문. 전체가 선택이라 본문 없이 호출해도 된다.
 *
 * @param deleteSource 어느 화면에서 지웠는지 (MY_DOOR / FEED). 통계용이라 없어도 삭제는 진행된다
 * @param rewardedAdCompleted 보상형 광고 시청 완료 여부. 1차는 기록만 하고 삭제 가부를 가르지 않는다
 */
@Schema(description = "전단지 삭제 요청 (선택)")
public record DoorAdDeleteRequest(
        @Schema(
                        description = "삭제 경로",
                        example = "FEED",
                        allowableValues = {"MY_DOOR", "FEED"})
                String deleteSource,
        @Schema(description = "보상형 광고 시청 완료 여부", example = "true") Boolean rewardedAdCompleted) {

    public DoorAdDeleteCommand toCommand() {
        return DoorAdDeleteCommand.of(deleteSource, rewardedAdCompleted);
    }
}
