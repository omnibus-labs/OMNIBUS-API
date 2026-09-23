package umonaz.omnibus.api.users.request;

import io.swagger.v3.oas.annotations.media.Schema;
import umonaz.omnibus.users.domain.command.NotificationSettingParam;

/** 알림 설정 부분 수정. 전달한 필드만 반영되고 나머지는 기존 값이 유지된다. */
public record NotificationSettingRequest(
        @Schema(description = "인연 요청 알림", example = "true") Boolean inyeonRequest,
        @Schema(description = "인연 수락 알림", example = "true") Boolean inyeonAcceptance,
        @Schema(description = "새 포스트잇 알림", example = "true") Boolean newPostit,
        @Schema(description = "새 낙서 알림", example = "true") Boolean newDoodle,
        @Schema(description = "전단지 삭제 알림", example = "true") Boolean flyerDeleted,
        @Schema(description = "부고 앱 푸시 알림", example = "true") Boolean obiAppNoti,
        @Schema(description = "부고 SMS 알림", example = "true") Boolean obiSmsNoti,
        @Schema(description = "이벤트 알림", example = "true") Boolean eventNoti,
        @Schema(description = "노크 수신 알림 — 다른 사용자가 내 문에 노크했을 때", example = "true") Boolean knockReceived,
        @Schema(description = "방문 허가 알림 — 내 노크에 방문 허가를 받았을 때", example = "true") Boolean knockVisitGranted) {

    public NotificationSettingParam toParam() {
        return NotificationSettingParam.builder()
                .inyeonRequest(inyeonRequest)
                .inyeonAcceptance(inyeonAcceptance)
                .newPostit(newPostit)
                .newDoodle(newDoodle)
                .flyerDeleted(flyerDeleted)
                .obiAppNoti(obiAppNoti)
                .obiSmsNoti(obiSmsNoti)
                .eventNoti(eventNoti)
                .knockReceived(knockReceived)
                .knockVisitGranted(knockVisitGranted)
                .build();
    }
}
