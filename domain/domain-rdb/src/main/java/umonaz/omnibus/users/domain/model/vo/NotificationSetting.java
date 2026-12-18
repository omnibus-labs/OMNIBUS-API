package umonaz.omnibus.users.domain.model.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Embeddable
@Builder
@Setter(AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationSetting {

    @Column(name = "inyeon_request", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean inyeonRequest = false;

    @Column(name = "inyeon_acceptance", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean inyeonAcceptance = false;

    @Column(name = "new_memo", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean newPostit = false;

    @Column(name = "new_doodle", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean newDoodle = false;

    @Column(name = "flyer_deleted", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean flyerDeleted = false;

    @Column(name = "obi_app_noti", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean obiAppNoti = false;

    @Column(name = "obi_sms_noti", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean obiSmsNoti = false;

    @Column(name = "event_noti", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean eventNoti = false;

    @Column(name = "knock_received", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean knockReceived = false;

    @Column(name = "knock_visit_granted", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean knockVisitGranted = false;

    public static NotificationSetting allEnabled() {
        return NotificationSetting.builder()
                .inyeonRequest(true)
                .inyeonAcceptance(true)
                .newPostit(true)
                .newDoodle(true)
                .flyerDeleted(true)
                .obiAppNoti(true)
                .obiSmsNoti(true)
                .eventNoti(true)
                .knockReceived(true)
                .knockVisitGranted(true)
                .build();
    }
}
