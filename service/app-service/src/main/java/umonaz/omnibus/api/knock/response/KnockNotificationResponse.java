package umonaz.omnibus.api.knock.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.knock.projection.KnockNotification;

/**
 * 노크 알림 응답. 받은 노크와 방문 허가가 같은 스키마를 쓴다.
 *
 * <p>두 목록이 그리는 것은 「누가 · 언제 · 언제까지」로 같다. 스키마를 하나로 두면 통합 알림 목록에서 타입만 갈라 한 모델로 그릴 수 있고, 알림 ID 가 곧
 * 노크 ID 라 허가·삭제 API 로 그대로 이어진다.
 *
 * <p>받는 사람은 항상 로그인 사용자라 따로 내려주지 않는다. {@code userId} 는 반대편 사람이다.
 *
 * <p>이름은 마스킹하지 않는다. 문 주인이 누구의 노크인지 알아야 허가 여부를 정할 수 있다.
 *
 * <p>{@code granted} 는 허가 여부의 단일 기준이다. 받은 노크 목록은 허가한 노크도 응답 기한까지 그대로 두므로 이 값으로 「허가하기」와 「허가됨」을
 * 가른다. {@code grantedAt} · {@code visitExpiresAt} 은 허가 전이면 {@code null} 이며, 필드 자체는 지우지 않는다. 값에 따라
 * 키가 사라지면 클라이언트가 「허가 안 함」과 「필드를 못 받음」을 구분하지 못한다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class KnockNotificationResponse {

    /**
     * 시각 형식.
     *
     * <p>{@code LocalDateTime#toString()} 은 초가 0 이면 초를 지운다("10:00:00" 이 아니라 "10:00"). 같은 API 가 값에
     * 따라 길이가 다른 문자열을 내보내면 클라이언트 파서가 한쪽에서만 깨진다. 자리를 고정한다.
     *
     * <p>값은 KST 벽시계다. 무료 노크가 KST 자정에 초기화되므로 노크의 모든 시각을 같은 기준으로 적는다.
     */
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
