package umonaz.omnibus.knock.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.knock.projection.KnockNotification;

@Getter
@RequiredArgsConstructor
@Builder
public final class KnockNotificationResponse {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Schema(description = "노크 알림 ID. 허가·삭제 API 의 경로 값이다", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String knockNotificationId;

    @Schema(description = "상대 사용자 ID. 받은 노크는 노크한 사람, 방문 허가는 문 주인", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String userId;

    @Schema(description = "상대 이름", example = "홍길동")
    private final String name;

    @Schema(description = "회원가입 고유번호", example = "APPLE-0042", nullable = true)
    private final String userCode;

    @Schema(
            description = "프로필 이미지 URL. 설정하지 않았으면 응답에서 빠진다",
            example = "https://cdn.example.com/api/asset/abc123",
            nullable = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String profileImageUrl;

    @Schema(description = "받은 노크는 노크한 시각, 방문 허가는 허가된 시각(KST)", example = "2026-08-29T10:00:00")
    private final String occurredAt;

    @Schema(description = "받은 노크는 응답 기한, 방문 허가는 방문 기한(KST). 각각 24시간이다", example = "2026-08-30T10:00:00")
    private final String expiresAt;

    @Schema(description = "문 주인이 방문을 허가했는지. 받은 노크 목록에서 「허가하기」와 「허가됨」을 가르는 값이다", example = "false")
    private final boolean granted;

    @Schema(description = "허가 시각(KST). 아직 허가하지 않았으면 null", example = "2026-08-29T13:00:00", nullable = true)
    private final String grantedAt;

    @Schema(
            description = "방문 유효 기한(KST). 허가 시각 + 24시간. 아직 허가하지 않았으면 null",
            example = "2026-08-30T13:00:00",
            nullable = true)
    private final String visitExpiresAt;

    public static KnockNotificationResponse of(final KnockNotification notification) {
        return KnockNotificationResponse.builder()
                .knockNotificationId(notification.knockId().toString())
                .userId(notification.userId().toString())
                .name(notification.name())
                .userCode(notification.userCode())
                .profileImageUrl(notification.profileImageUrl())
                .occurredAt(format(notification.occurredAt()))
                .expiresAt(format(notification.expiresAt()))
                .granted(Objects.nonNull(notification.grantedAt()))
                .grantedAt(format(notification.grantedAt()))
                .visitExpiresAt(format(notification.visitExpiresAt()))
                .build();
    }

    private static String format(final LocalDateTime time) {
        return Objects.isNull(time) ? null : TIME_FORMAT.format(time);
    }
}
