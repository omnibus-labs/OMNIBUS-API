package umonaz.omnibus.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class UnreadCountResponse {

    @Schema(description = "아직 읽지 않은 알림 수", example = "3")
    private final long unreadCount;

    public static UnreadCountResponse of(final long unreadCount) {
        return new UnreadCountResponse(unreadCount);
    }
}
