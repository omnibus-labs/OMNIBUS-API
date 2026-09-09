package umonaz.omnibus.api.notification.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.notification.projection.DoorActivity;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.utils.KstTime;

/**
 * 문 활동 알림 한 줄.
 *
 * <p>노크 알림({@code KnockNotificationResponse})과 같은 평면 스키마다. 알림 페이지가 활동·소식·노크를 한
 * 화면에서 그리므로 「누가 · 무엇을 · 언제」의 모양이 탭마다 달라지면 클라이언트가 모델을 따로 두게 된다.
 *
 * <p>받는 사람은 항상 로그인 사용자라 내려주지 않는다. {@code userId} 는 활동을 남긴 상대다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class DoorActivityResponse {

    @Schema(description = "알림 ID. 삭제 API 의 경로 값이다", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String doorActivityNotificationId;

    @Schema(description = "활동 종류", example = "NEW_POSTIT")
    private final DoorActivityType activityType;

    @Schema(
            description = "딥링크 대상 ID. NEW_POSTIT 이면 포스트잇 ID, NEW_DOODLE 이면 낙서 이미지(asset) ID."
                    + " 대상이 이미 삭제되었으면 열리지 않을 수 있으니 실패를 허용하고 문 화면으로 대체한다",
            example = "550e8400-e29b-41d4-a716-446655440000",
            nullable = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String relatedId;

    @Schema(description = "활동을 남긴 사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String userId;

    @Schema(description = "활동을 남긴 사용자 이름", example = "홍길동")
    private final String name;

    @Schema(description = "회원가입 고유번호", example = "APPLE-0042", nullable = true)
    private final String userCode;

    @Schema(
            description = "프로필 이미지 URL. 설정하지 않았으면 응답에서 빠진다",
            example = "https://cdn.example.com/api/asset/abc123",
            nullable = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String profileImageUrl;

    @Schema(description = "활동이 일어난 시각(KST)", example = "2026-09-16T10:00:00+09:00")
    private final String occurredAt;

    @Schema(description = "이미 읽은 알림인지. 목록에서 미읽음 표시를 가르는 값이다", example = "false")
    private final boolean read;

    public static DoorActivityResponse of(final DoorActivity activity) {
        return DoorActivityResponse.builder()
                .doorActivityNotificationId(activity.notificationId().toString())
                .activityType(activity.activityType())
                .relatedId(text(activity.relatedEntityId()))
                .userId(activity.actorUserId().toString())
                .name(activity.actorName())
                .userCode(activity.actorUserCode())
                .profileImageUrl(activity.actorProfileImageUrl())
                .occurredAt(KstTime.iso(activity.occurredAt()))
                .read(activity.read())
                .build();
    }

    private static String text(final UUID id) {
        return Objects.isNull(id) ? null : id.toString();
    }
}
