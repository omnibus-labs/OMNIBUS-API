package umonaz.omnibus.users.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.consent.domain.model.constant.ConsentType;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;
import umonaz.omnibus.consent.port.out.UserConsentHistorySaver;
import umonaz.omnibus.users.domain.command.NotificationSettingParam;
import umonaz.omnibus.users.domain.command.UserSettingsPatchCommand;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("EditUserSettingUseCase")
class EditUserSettingUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private UserConsentHistorySaver userConsentHistorySaver;

    @Mock
    private AssetLoader assetLoader;

    @InjectMocks
    private EditUserSettingUseCase editUserSettingUseCase;

    private Users userWith(final Setting setting) {
        return Users.builder().id(UUID.randomUUID()).setting(setting).build();
    }

    @Nested
    @DisplayName("patch — 설정 부분 수정")
    class Patch {

        @Test
        @DisplayName("전달한 필드만 반영하고 나머지는 유지한다")
        void patch_appliesOnlyProvidedFields() {
            Users user = userWith(Setting.builder()
                    .allowPhoneSearch(false)
                    .marketingConsent(true)
                    .adConsent(true)
                    .build());
            given(userLoader.loadById(user.getId())).willReturn(user);

            editUserSettingUseCase.patch(
                    user.getId(),
                    UserSettingsPatchCommand.builder().allowPhoneSearch(true).build());

            assertThat(user.getSetting().getAllowPhoneSearch()).isTrue();
            assertThat(user.getSetting().getMarketingConsent()).isTrue();
            assertThat(user.getSetting().getAdConsent()).isTrue();
        }

        @Test
        @DisplayName("앱 진입 잠금만 보내면 그 값만 바뀌고 나머지는 유지한다")
        void patch_requireAppLockOnLaunchOnly() {
            Users user = userWith(Setting.builder().allowPhoneSearch(true).build());
            given(userLoader.loadById(user.getId())).willReturn(user);

            editUserSettingUseCase.patch(
                    user.getId(),
                    UserSettingsPatchCommand.builder()
                            .requireAppLockOnLaunch(false)
                            .build());

            assertThat(user.getSetting().getRequireAppLockOnLaunch()).isFalse();
            assertThat(user.getSetting().getAllowPhoneSearch()).isTrue();
            then(userConsentHistorySaver).should(never()).execute(anyList());
        }

        @Test
        @DisplayName("앱 진입 잠금을 보내지 않으면 기존 값을 유지한다")
        void patch_withoutRequireAppLockOnLaunch_keepsValue() {
            Users user =
                    userWith(Setting.builder().requireAppLockOnLaunch(false).build());
            given(userLoader.loadById(user.getId())).willReturn(user);

            editUserSettingUseCase.patch(
                    user.getId(),
                    UserSettingsPatchCommand.builder().allowPhoneSearch(true).build());

            assertThat(user.getSetting().getRequireAppLockOnLaunch()).isFalse();
        }

        @Test
        @DisplayName("알림 설정도 전달한 항목만 바뀐다")
        void patch_appliesOnlyProvidedNotifications() {
            Users user = userWith(Setting.createDefault());
            user.getSetting().getNotificationSetting().setInyeonRequest(true);
            given(userLoader.loadById(user.getId())).willReturn(user);

            editUserSettingUseCase.patch(
                    user.getId(),
                    UserSettingsPatchCommand.builder()
                            .notificationSetting(NotificationSettingParam.builder()
                                    .newPostit(true)
                                    .build())
                            .build());

            var notification = user.getSetting().getNotificationSetting();
            assertThat(notification.getNewPostit()).isTrue();
            assertThat(notification.getInyeonRequest()).isTrue();
            assertThat(notification.getNewDoodle()).isFalse();
        }

        @Test
        @DisplayName("마케팅·광고 동의가 바뀌면 동의 이력을 남긴다")
        void patch_consentChanged_recordsHistory() {
            Users user = userWith(
                    Setting.builder().marketingConsent(false).adConsent(false).build());
            given(userLoader.loadById(user.getId())).willReturn(user);

            editUserSettingUseCase.patch(
                    user.getId(),
                    UserSettingsPatchCommand.builder()
                            .marketingConsent(true)
                            .adConsent(true)
                            .context(new ConsentContext("203.0.113.7", "omnibus-app/1.0"))
                            .build());

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<UserConsentHistory>> captor = ArgumentCaptor.forClass(List.class);
            then(userConsentHistorySaver).should().execute(captor.capture());

            assertThat(captor.getValue())
                    .extracting(UserConsentHistory::getConsentType)
                    .containsExactlyInAnyOrder(ConsentType.MARKETING, ConsentType.AD);
            assertThat(captor.getValue()).allSatisfy(history -> {
                assertThat(history.getAgreed()).isTrue();
                assertThat(history.getIpAddress()).isEqualTo("203.0.113.7");
            });
        }

        @Test
        @DisplayName("같은 값을 다시 보내면 동의 이력을 남기지 않는다")
        void patch_consentUnchanged_doesNotRecordHistory() {
            Users user = userWith(
                    Setting.builder().marketingConsent(true).adConsent(false).build());
            given(userLoader.loadById(user.getId())).willReturn(user);

            editUserSettingUseCase.patch(
                    user.getId(),
                    UserSettingsPatchCommand.builder()
                            .marketingConsent(true)
                            .adConsent(false)
                            .build());

            then(userConsentHistorySaver).should(never()).execute(anyList());
        }

        @Test
        @DisplayName("동의와 무관한 설정만 바꾸면 이력을 남기지 않는다")
        void patch_nonConsentFieldOnly_doesNotRecordHistory() {
            Users user = userWith(Setting.createDefault());
            given(userLoader.loadById(user.getId())).willReturn(user);

            editUserSettingUseCase.patch(
                    user.getId(),
                    UserSettingsPatchCommand.builder().allowPhoneSearch(true).build());

            then(userConsentHistorySaver).should(never()).execute(anyList());
        }

        @Test
        @DisplayName("설정이 null 인 기존 사용자도 기본값으로 채운 뒤 수정한다")
        void patch_nullSetting_initializesDefault() {
            Users user = Users.builder().id(UUID.randomUUID()).build();
            given(userLoader.loadById(user.getId())).willReturn(user);

            editUserSettingUseCase.patch(
                    user.getId(),
                    UserSettingsPatchCommand.builder().allowPhoneSearch(true).build());

            assertThat(user.getSetting()).isNotNull();
            assertThat(user.getSetting().getAllowPhoneSearch()).isTrue();
            assertThat(user.getSetting().getNotificationSetting()).isNotNull();
        }
    }
}
