package umonaz.omnibus.api.postit.response;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyEligibility;

/**
 * 특정 문 하나에 대한 「문 주인에게만 공개」 작성 가능 여부.
 *
 * @param canWriteOwnerOnly 지금 저장하면 통과하는지. 앱은 이 값만 보고 저장 여부를 정한다
 * @param inyeon 문 주인과 인연인지. 인연은 무료다
 * @param entitled 남은 유료 권한이 있는지. 구매 다이얼로그를 띄울지 가른다
 * @param remainingCredits 남은 유료 권한 횟수
 */
@Schema(description = "「문 주인에게만 공개」 작성 가능 여부")
public record OwnerOnlyEligibilityResponse(
        @Schema(description = "지금 「문 주인에게만 공개」로 저장하면 통과하는지. inyeon 또는 entitled 이면 true", example = "false")
                boolean canWriteOwnerOnly,
        @Schema(description = "이 문 주인과 인연(양방향 수락 완료)인지. 인연이면 무료", example = "false") boolean inyeon,
        @Schema(description = "남은 유료 권한이 있는지", example = "false") boolean entitled,
        @Schema(description = "남은 유료 권한 횟수. 1회 소비형이라 저장 1회마다 하나씩 줄어든다", example = "0") int remainingCredits) {

    public static OwnerOnlyEligibilityResponse of(final OwnerOnlyEligibility eligibility) {
        return new OwnerOnlyEligibilityResponse(
                eligibility.canWriteOwnerOnly(),
                eligibility.inyeon(),
                eligibility.entitled(),
                eligibility.remainingCredits());
    }
}
