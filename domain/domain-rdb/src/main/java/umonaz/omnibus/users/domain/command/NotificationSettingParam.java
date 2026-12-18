package umonaz.omnibus.users.domain.command;

import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;

@Builder
public record NotificationSettingParam(
        Boolean inyeonRequest,
        Boolean inyeonAcceptance,
        Boolean newPostit,
        Boolean newDoodle,
        Boolean flyerDeleted,
        Boolean obiAppNoti,
        Boolean obiSmsNoti,
        Boolean eventNoti,
        Boolean knockReceived,
        Boolean knockVisitGranted) {

    public boolean isEmpty() {
        return Objects.isNull(inyeonRequest)
                && Objects.isNull(inyeonAcceptance)
                && Objects.isNull(newPostit)
                && Objects.isNull(newDoodle)
                && Objects.isNull(flyerDeleted)
                && Objects.isNull(obiAppNoti)
                && Objects.isNull(obiSmsNoti)
                && Objects.isNull(eventNoti)
                && Objects.isNull(knockReceived)
                && Objects.isNull(knockVisitGranted);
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
        if (Objects.nonNull(knockReceived)) {
            target.setKnockReceived(knockReceived);
        }
        if (Objects.nonNull(knockVisitGranted)) {
            target.setKnockVisitGranted(knockVisitGranted);
        }
    }
}
