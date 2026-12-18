package umonaz.omnibus.knock.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.knock.projection.VisitAccess;

@Getter
@RequiredArgsConstructor
@Builder
public final class VisitAccessResponse {

    @Schema(description = "방문할 수 있으면 true", example = "true")
    private final boolean canVisit;

    @Schema(description = "방문 기한까지 남은 시간(초). 방문할 수 없으면 0", example = "3600")
    private final long remainingSeconds;

    public static VisitAccessResponse of(final VisitAccess visitAccess) {
        return VisitAccessResponse.builder()
                .canVisit(visitAccess.canVisit())
                .remainingSeconds(visitAccess.remainingSeconds())
                .build();
    }
}
