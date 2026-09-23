package umonaz.omnibus.api.notification.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 알림함 미읽음 수. MyDoor AppBar 뱃지가 쓰는 값이다.
 *
 * <p>숫자 하나를 객체로 감싸는 것은 뱃지에 붙일 값이 늘어날 여지가 있기 때문이다(탭별 분리 등). 본문이 정수 하나면
 * 필드를 더하는 순간 응답 형태가 통째로 바뀌어 클라이언트가 함께 깨진다.
 *
 * <p>활동 탭과 소식 탭이 같은 응답을 쓴다. 뱃지 하나를 그리려고 두 응답 모델을 두지 않는다.
 */
@Getter
@RequiredArgsConstructor
public final class UnreadCountResponse {

    @Schema(description = "아직 읽지 않은 알림 수", example = "3")
    private final long unreadCount;

    public static UnreadCountResponse of(final long unreadCount) {
        return new UnreadCountResponse(unreadCount);
    }
}
