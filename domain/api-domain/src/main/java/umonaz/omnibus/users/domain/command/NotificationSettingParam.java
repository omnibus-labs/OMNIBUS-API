package umonaz.omnibus.users.domain.command;

import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;

/**
 * 알림 설정 부분 수정 파라미터.
 *
 * <p>모든 필드가 wrapper 타입이며 null 은 "요청에 없음 = 기존 값 유지" 를 뜻한다. 저장소의 다른 PATCH 와 동일하게 명시적 null 과 미전송을 구분하지 않는다.
 */
@Builder
public record NotificationSettingParam(
        Boolean inyeonRequest,
        Boolean inyeonAcceptance,
        Boolean newPostit,
        Boolean newDoodle,
        Boolean flyerDeleted,
        Boolean obiAppNoti,
        Boolean obiSmsNoti,
        Boolean eventNoti) {

    public boolean isEmpty() {
        return Objects.isNull(inyeonRequest)
                && Objects.isNull(inyeonAcceptance)
                && Objects.isNull(newPostit)
                && Objects.isNull(newDoodle)
                && Objects.isNull(flyerDeleted)
                && Objects.isNull(obiAppNoti)
                && Objects.isNull(obiSmsNoti)
                && Objects.isNull(eventNoti);
    }

    public void applyTo(final NotificationSetting target) {
        if (Objects.nonNull(inyeonRequest)) {
            target.setInyeonRequest(inyeonRequest);
        }
        if (Objects.nonNull(inyeonAcceptance)) {
            target.setInyeonAcceptance(inyeonAcceptance);
        }
        if (Objects.nonNull(newPostit)) {
            target.setNewPostit(newPostit);
        }
        if (Objects.nonNull(newDoodle)) {
            target.setNewDoodle(newDoodle);
        }
        if (Objects.nonNull(flyerDeleted)) {
            target.setFlyerDeleted(flyerDeleted);
        }
        if (Objects.nonNull(obiAppNoti)) {
            target.setObiAppNoti(obiAppNoti);
        }
        if (Objects.nonNull(obiSmsNoti)) {
            target.setObiSmsNoti(obiSmsNoti);
        }
        if (Objects.nonNull(eventNoti)) {
            target.setEventNoti(eventNoti);
        }
    }
}
