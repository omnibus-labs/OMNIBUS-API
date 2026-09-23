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

    /** 새 포스트잇 알림. 컬럼명은 기존 데이터 호환을 위해 new_memo 를 유지한다. */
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

    /** 다른 사용자가 내 문에 노크했다. */
    @Column(name = "knock_received", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean knockReceived = false;

    /** 내가 보낸 노크에 문 주인이 방문을 허가했다. */
    @Column(name = "knock_visit_granted", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean knockVisitGranted = false;

    /**
     * 신규 가입자에게 적용할 알림 기본값. 10종 전부 켠 상태(opt-out)로 시작한다.
     *
     * <p>빌더 기본값(전부 false)은 컬럼 DEFAULT 및 설정이 NULL 인 기존 사용자의 방어 경로와 짝을 이루므로 그대로 둔다. 기존 사용자가 이 변경으로 알림이 켜지면
     * 안 되기 때문에, 켜는 값은 가입 경로에서만 이 팩토리로 명시한다.
     */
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
