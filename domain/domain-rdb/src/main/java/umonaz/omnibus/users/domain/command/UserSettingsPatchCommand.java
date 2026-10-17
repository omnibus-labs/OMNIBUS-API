package umonaz.omnibus.users.domain.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.consent.domain.model.constant.ConsentType;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;
import umonaz.omnibus.users.domain.model.vo.Setting;

/**
 * 사용자 설정 부분 수정.
 *
 * <p>null 은 "요청에 없음 = 기존 값 유지" 다. 마케팅·광고 동의는 설정값인 동시에 동의이므로, 값이 실제로 바뀔 때만 증적을 남긴다.
 */
@Builder
public record UserSettingsPatchCommand(
        Boolean allowPhoneSearch,
        Boolean marketingConsent,
        Boolean adConsent,
        Boolean receiveNonRelationObituary,
        Boolean requireAppLockOnLaunch,
        NotificationSettingParam notificationSetting,
        ConsentContext context) {

    public UserSettingsPatchCommand {
        if (context == null) {
            context = ConsentContext.empty();
        }
    }

    public boolean isEmpty() {
        return Objects.isNull(allowPhoneSearch)
                && Objects.isNull(marketingConsent)
                && Objects.isNull(adConsent)
                && Objects.isNull(receiveNonRelationObituary)
                && Objects.isNull(requireAppLockOnLaunch)
                && (Objects.isNull(notificationSetting) || notificationSetting.isEmpty());
    }

    /**
     * 실제로 값이 바뀌는 동의 항목의 증적만 만든다.
     *
     * <p>{@link #applyTo} 보다 <b>먼저</b> 호출해야 한다. 변경 전 값과 비교하기 때문이다.
     */
    public List<UserConsentHistory> toChangedConsentHistories(final UUID userId, final Setting before) {
        final List<UserConsentHistory> histories = new ArrayList<>();
        if (isChanged(marketingConsent, before.getMarketingConsent())) {
            histories.add(UserConsentHistory.of(userId, ConsentType.MARKETING, marketingConsent, null, context));
        }
        if (isChanged(adConsent, before.getAdConsent())) {
            histories.add(UserConsentHistory.of(userId, ConsentType.AD, adConsent, null, context));
        }
        return histories;
    }

    public void applyTo(final Setting target) {
        if (Objects.nonNull(allowPhoneSearch)) {
            target.setAllowPhoneSearch(allowPhoneSearch);
        }
        if (Objects.nonNull(marketingConsent)) {
            target.setMarketingConsent(marketingConsent);
        }
        if (Objects.nonNull(adConsent)) {
            target.setAdConsent(adConsent);
        }
        if (Objects.nonNull(receiveNonRelationObituary)) {
            target.setReceiveNonRelationObituary(receiveNonRelationObituary);
        }
        if (Objects.nonNull(requireAppLockOnLaunch)) {
            target.setRequireAppLockOnLaunch(requireAppLockOnLaunch);
        }
        if (Objects.nonNull(notificationSetting)) {
            notificationSetting.applyTo(target.getNotificationSetting());
        }
    }

    private static boolean isChanged(final Boolean requested, final Boolean current) {
        return Objects.nonNull(requested) && !requested.equals(current);
    }
}
