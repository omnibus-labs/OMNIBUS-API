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

    /** 알림 설정 객체 */
    @Embedded
    @Builder.Default
    private NotificationSetting notificationSetting =
            NotificationSetting.builder().build();

    /** 가입 시점의 기본 설정. 알림 8종은 전부 false(opt-in) 이다. */
    public static Setting createDefault() {
        return Setting.builder().build();
    }
}
