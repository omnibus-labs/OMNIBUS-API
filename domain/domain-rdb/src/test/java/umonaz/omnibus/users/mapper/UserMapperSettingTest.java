package umonaz.omnibus.users.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.auth.domain.PepperCommand;
import umonaz.omnibus.auth.domain.nice.NiceVerifiedUser;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.mapper.UserMapper.UserMapperImpl;

/**
 * 가입 시점에 만들어지는 설정 기본값을 확인한다.
 *
 * <p>이 경로는 ciHash 매칭에 실패한 신규 사용자만 지나가므로, 여기서 켜는 알림은 신규 가입자에게만 적용된다. 기존 사용자는 NiceAuthFacade 가
 * syncVerifiedIdentity 로만 갱신해 설정을 건드리지 않는다.
 */
@DisplayName("UserMapper — 가입 시 설정 기본값")
class UserMapperSettingTest {

    private final UserMapper userMapper = new UserMapperImpl();

    private Users mapNewUser() {
        NiceVerifiedUser verified = new NiceVerifiedUser(
                "req-1",
                "20260823120000",
                "site",
                "res-1",
                "M",
                "홍길동",
                "%ED%99%8D",
                "19900101",
                "1",
                "0",
                "SKT",
                "01012345678",
                "ci-value",
                "di-value",
                "",
                "0000");
        PepperCommand pepper =
                PepperCommand.builder().ciHash("ci-hash").diHash("di-hash").build();

        return userMapper.niceMap(verified, pepper);
    }

    @Test
    @DisplayName("신규 가입자의 알림 10종은 전부 true 다")
    void niceMap_enablesAllNotifications() {
        NotificationSetting notification = mapNewUser().getSetting().getNotificationSetting();

        assertThat(notification.getInyeonRequest()).isTrue();
        assertThat(notification.getInyeonAcceptance()).isTrue();
        assertThat(notification.getNewPostit()).isTrue();
        assertThat(notification.getNewDoodle()).isTrue();
        assertThat(notification.getFlyerDeleted()).isTrue();
        assertThat(notification.getObiAppNoti()).isTrue();
        assertThat(notification.getObiSmsNoti()).isTrue();
        assertThat(notification.getEventNoti()).isTrue();
        assertThat(notification.getKnockReceived()).isTrue();
        assertThat(notification.getKnockVisitGranted()).isTrue();
    }

    @Test
    @DisplayName("알림 외 설정은 켜지 않는다 — 검색 허용·동의·비인연 부고는 false")
    void niceMap_leavesNonNotificationSettingsOff() {
        Setting setting = mapNewUser().getSetting();

        assertThat(setting.getAllowPhoneSearch()).isFalse();
        assertThat(setting.getMarketingConsent()).isFalse();
        assertThat(setting.getAdConsent()).isFalse();
        assertThat(setting.getReceiveNonRelationObituary()).isFalse();
    }

    @Test
    @DisplayName("신규 가입자는 앱 진입 시 잠금 해제를 요구받는다")
    void niceMap_requiresAppLockOnLaunch() {
        assertThat(mapNewUser().getSetting().getRequireAppLockOnLaunch()).isTrue();
    }

    @Test
    @DisplayName("방어값(createDefault)도 앱 진입 잠금은 true 다 — 컬럼 DEFAULT 와 같다")
    void createDefault_requiresAppLockOnLaunch() {
        assertThat(Setting.createDefault().getRequireAppLockOnLaunch()).isTrue();
    }

    @Test
    @DisplayName("설정이 NULL 인 기존 사용자용 방어값(createDefault)은 알림이 전부 false 로 남는다")
    void createDefault_keepsNotificationsOff() {
        NotificationSetting notification = Setting.createDefault().getNotificationSetting();

        assertThat(notification.getInyeonRequest()).isFalse();
        assertThat(notification.getObiSmsNoti()).isFalse();
        assertThat(notification.getEventNoti()).isFalse();
        assertThat(notification.getKnockReceived()).isFalse();
        assertThat(notification.getKnockVisitGranted()).isFalse();
    }
}
