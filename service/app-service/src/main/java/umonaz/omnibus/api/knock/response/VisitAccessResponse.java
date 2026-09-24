package umonaz.omnibus.api.knock.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.knock.projection.VisitAccess;

/**
 * 방문 가능 여부 응답.
 *
 * <p>방 입장 판단 API 와는 다른 값이다. 그쪽은 문 주인이 정한 방문 권한 설정을, 이쪽은 노크로 받은 한시적 허가가 살아 있는지를 본다.
 */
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
