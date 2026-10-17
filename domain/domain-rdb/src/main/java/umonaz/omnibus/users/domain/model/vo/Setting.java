package umonaz.omnibus.users.domain.model.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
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
public class Setting {

    /** 연락처 검색 허용 여부 */
    @Column(name = "allow_phone_search", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean allowPhoneSearch = false;

    /** 마케팅 정보 활용 동의 여부 */
    @Column(name = "marketing_consent", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean marketingConsent = false;

    /** 광고 수신 동의 여부 */
    @Column(name = "ad_consent", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean adConsent = false;

    /** 비인연 부고 수신 여부 */
    @Column(name = "receive_non_relation_obituary", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean receiveNonRelationObituary = false;

    /** 앱 진입(로그인·세션 복구) 시 잠금 해제 요구 여부 */
    @Column(name = "require_app_lock_on_launch", columnDefinition = "BOOLEAN DEFAULT TRUE")
    @Builder.Default
    private Boolean requireAppLockOnLaunch = true;

    /** 알림 설정 객체 */
    @Embedded
    @Builder.Default
    private NotificationSetting notificationSetting =
            NotificationSetting.builder().build();

    /**
     * 컬럼 DEFAULT 와 동일한 최소 설정. 앱 진입 잠금만 true 이고 알림 10종을 포함한 나머지는 전부 false 다.
     *
     * <p>설정 embeddable 이 NULL 인 기존 사용자를 조회·수정할 때 채워 넣는 방어값이라 "끈 상태" 를 유지해야 한다. 신규 가입자의 기본값은
     * {@link #createForEnrollment()} 를 쓴다.
     */
    public static Setting createDefault() {
        return Setting.builder().build();
    }

    /**
     * 신규 가입자의 기본 설정. 알림 10종과 앱 진입 잠금만 켜고(opt-out) 나머지는 전부 false 다.
     *
     * <p>연락처 검색 허용·비인연 부고 수신은 프라이버시에 직접 닿아 사용자가 직접 켜야 하고, 마케팅·광고 동의는 온보딩에서 받은 값으로 덮어써지므로 여기서는 false
     * 로 둔다.
     */
    public static Setting createForEnrollment() {
        return Setting.builder()
                .notificationSetting(NotificationSetting.allEnabled())
                .build();
    }
}
