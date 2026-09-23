package umonaz.omnibus.api.users.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;

@Getter
@RequiredArgsConstructor
@Builder
public final class NotificationSettingResponse {

    @Schema(description = "인연 요청 알림", example = "true")
    private final Boolean inyeonRequest;

    @Schema(description = "인연 수락 알림", example = "true")
    private final Boolean inyeonAcceptance;

    @Schema(description = "새 포스트잇 알림", example = "true")
    private final Boolean newPostit;

    @Schema(description = "새 낙서 알림", example = "true")
    private final Boolean newDoodle;

    @Schema(description = "전단지 삭제 알림", example = "true")
    private final Boolean flyerDeleted;

    @Schema(description = "부고 앱 푸시 알림", example = "true")
    private final Boolean obiAppNoti;

    @Schema(description = "부고 SMS 알림", example = "true")
    private final Boolean obiSmsNoti;

    @Schema(description = "이벤트 알림", example = "true")
    private final Boolean eventNoti;

    @Schema(description = "노크 수신 알림 — 다른 사용자가 내 문에 노크했을 때", example = "true")
    private final Boolean knockReceived;

    @Schema(description = "방문 허가 알림 — 내 노크에 방문 허가를 받았을 때", example = "true")
    private final Boolean knockVisitGranted;

    public static NotificationSettingResponse of(final NotificationSetting notificationSetting) {
        if (notificationSetting == null) {
            return NotificationSettingResponse.of(NotificationSetting.builder().build());
        }
        return NotificationSettingResponse.builder()
                .inyeonRequest(notificationSetting.getInyeonRequest())
                .inyeonAcceptance(notificationSetting.getInyeonAcceptance())
                .newPostit(notificationSetting.getNewPostit())
                .newDoodle(notificationSetting.getNewDoodle())
                .flyerDeleted(notificationSetting.getFlyerDeleted())
                .obiAppNoti(notificationSetting.getObiAppNoti())
                .obiSmsNoti(notificationSetting.getObiSmsNoti())
                .eventNoti(notificationSetting.getEventNoti())
                .knockReceived(notificationSetting.getKnockReceived())
                .knockVisitGranted(notificationSetting.getKnockVisitGranted())
                .build();
    }
}
