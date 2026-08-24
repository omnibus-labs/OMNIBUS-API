package umonaz.omnibus.api.knock.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.knock.projection.KnockResult;

/**
 * 노크 실행 결과 응답.
 *
 * <p>무료를 다 썼을 때 실패로 응답하지 않는다. 결제 화면으로 넘어가는 것은 정상 흐름이라, 앱이 에러 처리 경로에서 결제를 띄우게 만들 이유가 없다.
 * {@code requiresPayment} 가 true 면 {@code knockNotificationId} 는 없다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class KnockResultResponse {

    @Schema(
            description = "만들어진 노크 알림 ID. 문 주인이 이 ID 로 허가한다. 결제가 필요하면 응답에서 빠진다",
            example = "550e8400-e29b-41d4-a716-446655440000",
            nullable = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String knockNotificationId;

    @Schema(description = "오늘 무료 노크를 이미 썼으면 true. 앱은 결제 화면으로 넘어간다", example = "false")
    private final boolean requiresPayment;

    @Schema(description = "항상 false. 차단 여부는 노크한 쪽에 알리지 않는다." + " 차단된 상대의 노크는 문 주인의 목록 조회 시점에 걸러진다", example = "false")
    private final boolean blockedNoNotification;

    public static KnockResultResponse of(final KnockResult knockResult) {
        return KnockResultResponse.builder()
                .knockNotificationId(Objects.toString(knockResult.knockNotificationId(), null))
                .requiresPayment(knockResult.requiresPayment())
                .blockedNoNotification(knockResult.blockedNoNotification())
                .build();
    }
}
