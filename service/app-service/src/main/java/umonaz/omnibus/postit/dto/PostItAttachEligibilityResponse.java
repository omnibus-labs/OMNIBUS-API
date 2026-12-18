package umonaz.omnibus.postit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.postit.domain.projection.PostItAttachEligibility;

@Schema(description = "포스트잇 일일 작성 한도 — 작성 가능 여부")
public record PostItAttachEligibilityResponse(
        @Schema(description = "지금 저장하면 한도에 막히지 않는지. inyeon 이거나 무료·크레딧이 남아 있으면 true", example = "false")
                boolean canAttach,
        @Schema(description = "이 문 주인과 인연(양방향 수락 완료)인지. 인연이면 한도가 없다", example = "false") boolean inyeon,
        @Schema(description = "오늘(KST) 이 문에 남은 무료 횟수. 0 또는 1, KST 자정에 1로 돌아온다", example = "0") int freeRemainingToday,
        @Schema(description = "이 문에 쓸 수 있는 남은 유료 크레딧 수. 무료를 다 쓴 뒤에만 차감된다", example = "0") int paidCreditsRemaining) {

    public static PostItAttachEligibilityResponse of(final PostItAttachEligibility eligibility) {
        return new PostItAttachEligibilityResponse(
                eligibility.canAttach(),
                eligibility.inyeon(),
                eligibility.freeRemainingToday(),
                eligibility.paidCreditsRemaining());
    }
}
