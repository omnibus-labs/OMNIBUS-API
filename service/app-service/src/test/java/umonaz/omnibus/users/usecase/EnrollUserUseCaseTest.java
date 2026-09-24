package umonaz.omnibus.users.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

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
import umonaz.omnibus.consent.domain.command.OnboardConsentCommand;
import umonaz.omnibus.consent.domain.model.constant.ConsentType;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;
import umonaz.omnibus.consent.domain.model.entity.UserConsentHistory;
import umonaz.omnibus.consent.port.out.UserConsentHistorySaver;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.exception.ConsentRequiredException;
import umonaz.omnibus.users.exception.UserNotInvalidException;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.port.out.UserSaver;

@ExtendWith(MockitoExtension.class)
@DisplayName("EnrollUserUseCase")
class EnrollUserUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private UserSaver userSaver;

    @Mock
    private UserConsentHistorySaver userConsentHistorySaver;

    @InjectMocks
    private EnrollUserUseCase enrollUserUseCase;

    private static OnboardConsentCommand consent(final Boolean marketing, final Boolean ad) {
        return OnboardConsentCommand.builder()
                .termsAccepted(true)
                .privacyAccepted(true)
                .termsVersion("2026-09-02")
                .privacyVersion("2026-09-02")
                .marketingConsent(marketing)
                .adConsent(ad)
                .context(new ConsentContext("127.0.0.1", "omnibus-app/1.0"))
                .build();
    }

    @Nested
    @DisplayName("enroll — 온보딩 (동의 저장 + 도어/방 생성)")
    class Enroll {

        @Test
        @DisplayName("도어가 없는 신규 사용자는 도어/방을 생성하고 저장한다")
        void enroll_newUser_createsAndSaves() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder().id(userId).build();
            Users savedUser = Users.builder()
                    .id(userId)
                    .door(Door.builder().id(UUID.randomUUID()).build())
                    .setting(Setting.createDefault())
                    .build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(savedUser);

            Users result = enrollUserUseCase.enroll(userId, consent(false, false));

            then(userLoader).should().loadForUpdateById(userId);
            then(userSaver).should().execute(user);
            assertThat(result.getDoor()).isNotNull();
        }

        @Test
        @DisplayName("최초 온보딩 시 동의 이력 4건을 저장한다")
        void enroll_newUser_savesFourConsentHistories() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder().id(userId).build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(user);

            enrollUserUseCase.enroll(userId, consent(true, false));

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<UserConsentHistory>> captor = ArgumentCaptor.forClass(List.class);
            then(userConsentHistorySaver).should().execute(captor.capture());

            List<UserConsentHistory> histories = captor.getValue();
            assertThat(histories).hasSize(4);
            assertThat(histories)
                    .extracting(UserConsentHistory::getConsentType)
                    .containsExactlyInAnyOrder(
                            ConsentType.TERMS, ConsentType.PRIVACY, ConsentType.MARKETING, ConsentType.AD);
            assertThat(histories).allSatisfy(history -> {
                assertThat(history.getUserId()).isEqualTo(userId);
                assertThat(history.getConsentedAt()).isNotNull();
                assertThat(history.getIpAddress()).isEqualTo("127.0.0.1");
                assertThat(history.getUserAgent()).isEqualTo("omnibus-app/1.0");
            });
        }

        @Test
        @DisplayName("선택 동의는 사용자 설정에도 반영한다")
        void enroll_newUser_appliesOptionalConsentToSetting() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder().id(userId).build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(user);

            enrollUserUseCase.enroll(userId, consent(true, false));

            assertThat(user.getSetting().getMarketingConsent()).isTrue();
            assertThat(user.getSetting().getAdConsent()).isFalse();
        }

        @Test
        @DisplayName("마케팅에 동의하면 가입 시 켠 알림 10종이 그대로 유지된다")
        void enroll_newUser_keepsNotificationSettingFromEnrollment() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder()
                    .id(userId)
                    .setting(Setting.createForEnrollment())
                    .build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(user);

            enrollUserUseCase.enroll(userId, consent(true, true));

            var notification = user.getSetting().getNotificationSetting();
            assertThat(notification.getInyeonRequest()).isTrue();
            assertThat(notification.getInyeonAcceptance()).isTrue();
            assertThat(notification.getNewPostit()).isTrue();
            assertThat(notification.getNewDoodle()).isTrue();
            assertThat(notification.getFlyerDeleted()).isTrue();
            assertThat(notification.getObiAppNoti()).isTrue();
            assertThat(notification.getObiSmsNoti()).isTrue();
            assertThat(notification.getEventNoti()).isTrue();
        }

        @Test
        @DisplayName("설정이 NULL 인 기존 사용자가 온보딩해도 알림은 켜지지 않는다")
        void enroll_legacyUserWithNullSetting_keepsNotificationsOff() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder().id(userId).build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(user);

            enrollUserUseCase.enroll(userId, consent(false, false));

            var notification = user.getSetting().getNotificationSetting();
            assertThat(notification.getInyeonRequest()).isFalse();
            assertThat(notification.getObiSmsNoti()).isFalse();
            assertThat(notification.getEventNoti()).isFalse();
        }

        @Test
        @DisplayName("마케팅 동의를 거부하면 이벤트 알림만 꺼지고 나머지 7종은 유지된다")
        void enroll_marketingConsentDenied_turnsOffOnlyEventNoti() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder()
                    .id(userId)
                    .setting(Setting.createForEnrollment())
                    .build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(user);

            enrollUserUseCase.enroll(userId, consent(false, false));

            var notification = user.getSetting().getNotificationSetting();
            assertThat(notification.getEventNoti()).isFalse();
            assertThat(notification.getInyeonRequest()).isTrue();
            assertThat(notification.getInyeonAcceptance()).isTrue();
            assertThat(notification.getNewPostit()).isTrue();
            assertThat(notification.getNewDoodle()).isTrue();
            assertThat(notification.getFlyerDeleted()).isTrue();
            assertThat(notification.getObiAppNoti()).isTrue();
            assertThat(notification.getObiSmsNoti()).isTrue();
        }

        @Test
        @DisplayName("광고 수신만 동의하고 마케팅을 거부해도 이벤트 알림은 꺼진다")
        void enroll_adConsentOnly_stillTurnsOffEventNoti() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder()
                    .id(userId)
                    .setting(Setting.createForEnrollment())
                    .build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(user);

            enrollUserUseCase.enroll(userId, consent(false, true));

            assertThat(user.getSetting().getNotificationSetting().getEventNoti())
                    .isFalse();
        }

        @Test
        @DisplayName("도어와 방이 모두 있는 사용자는 저장 없이 기존 사용자를 반환하고 이력도 남기지 않는다")
        void enroll_alreadyOnboarded_returnsWithoutSaving() {
            UUID userId = UUID.randomUUID();
            Door existingDoor = Door.builder().id(UUID.randomUUID()).build();
            Room existingRoom = Room.builder().id(UUID.randomUUID()).build();
            Users user = Users.builder()
                    .id(userId)
                    .door(existingDoor)
                    .room(existingRoom)
                    .build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);

            Users result = enrollUserUseCase.enroll(userId, consent(true, true));

            then(userSaver).shouldHaveNoInteractions();
            then(userConsentHistorySaver).shouldHaveNoInteractions();
            assertThat(result.getDoor()).isSameAs(existingDoor);
            assertThat(result.getRoom()).isSameAs(existingRoom);
        }

        /**
         * 가입 직후 앱이 {@code GET /api/mydoor} 를 온보딩보다 먼저 부르면 문만 만들어진 채로 이 API 에 들어온다.
         *
         * <p>예전에는 문만 보고 온보딩을 마친 사용자로 여겨 그대로 돌려보냈다. 방이 끝내 비어 응답 조립에서 NPE(500)가 났고, 동의 이력도 남지
         * 않았다.
         */
        @Test
        @DisplayName("도어만 있고 방이 없으면 기존 도어는 두고 방만 만들어 저장하며, 동의 이력도 남긴다")
        void enroll_doorWithoutRoom_createsRoomOnlyAndSavesConsent() {
            UUID userId = UUID.randomUUID();
            Door existingDoor = Door.builder().id(UUID.randomUUID()).build();
            Users user = Users.builder().id(userId).door(existingDoor).build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(user);

            Users result = enrollUserUseCase.enroll(userId, consent(true, false));

            then(userSaver).should().execute(user);
            assertThat(result.getDoor()).isSameAs(existingDoor);
            assertThat(result.getRoom()).isNotNull();
            assertThat(result.getRoom().getUser()).isSameAs(user);
            assertThat(result.getRoom().getCurrentInterior()).isNotNull();
            assertThat(user.getSetting().getMarketingConsent()).isTrue();

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<UserConsentHistory>> captor = ArgumentCaptor.forClass(List.class);
            then(userConsentHistorySaver).should().execute(captor.capture());
            assertThat(captor.getValue()).hasSize(4);
        }

        @Test
        @DisplayName("방만 있고 도어가 없으면 기존 방은 두고 도어만 만들어 저장한다")
        void enroll_roomWithoutDoor_createsDoorOnly() {
            UUID userId = UUID.randomUUID();
            Room existingRoom = Room.builder().id(UUID.randomUUID()).build();
            Users user = Users.builder().id(userId).room(existingRoom).build();
            given(userLoader.loadForUpdateById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(user);

            Users result = enrollUserUseCase.enroll(userId, consent(false, false));

            then(userSaver).should().execute(user);
            assertThat(result.getRoom()).isSameAs(existingRoom);
            assertThat(result.getDoor()).isNotNull();
            assertThat(result.getDoor().getUser()).isSameAs(user);
            assertThat(result.getDoor().getCurrentDoorDecoration()).isNotNull();
            then(userConsentHistorySaver).should().execute(anyList());
        }

        @Test
        @DisplayName("필수 동의가 없으면 ConsentRequiredException 을 던지고 사용자 조회조차 하지 않는다")
        void enroll_missingRequiredConsent_throws() {
            UUID userId = UUID.randomUUID();
            OnboardConsentCommand rejected = OnboardConsentCommand.builder()
                    .termsAccepted(false)
                    .privacyAccepted(true)
                    .termsVersion("2026-09-02")
                    .privacyVersion("2026-09-02")
                    .marketingConsent(false)
                    .adConsent(false)
                    .build();

            assertThatThrownBy(() -> enrollUserUseCase.enroll(userId, rejected))
                    .isInstanceOf(ConsentRequiredException.class);

            then(userLoader).shouldHaveNoInteractions();
            then(userSaver).shouldHaveNoInteractions();
            then(userConsentHistorySaver).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("약관 버전이 비어 있으면 ConsentRequiredException 을 던진다")
        void enroll_blankVersion_throws() {
            UUID userId = UUID.randomUUID();
            OnboardConsentCommand blankVersion = OnboardConsentCommand.builder()
                    .termsAccepted(true)
                    .privacyAccepted(true)
                    .termsVersion("  ")
                    .privacyVersion("2026-09-02")
                    .marketingConsent(false)
                    .adConsent(false)
                    .build();

            assertThatThrownBy(() -> enrollUserUseCase.enroll(userId, blankVersion))
                    .isInstanceOf(ConsentRequiredException.class);
        }

        @Test
        @DisplayName("선택 동의 값이 null 이면 ConsentRequiredException 을 던진다")
        void enroll_nullOptionalConsent_throws() {
            UUID userId = UUID.randomUUID();

            assertThatThrownBy(() -> enrollUserUseCase.enroll(userId, consent(null, false)))
                    .isInstanceOf(ConsentRequiredException.class);
        }

        @Test
        @DisplayName("동의 자체가 없으면 ConsentRequiredException 을 던진다")
        void enroll_nullConsent_throws() {
            assertThatThrownBy(() -> enrollUserUseCase.enroll(UUID.randomUUID(), null))
                    .isInstanceOf(ConsentRequiredException.class);
        }

        @Test
        @DisplayName("존재하지 않는 사용자 요청 시 UserNotInvalidException 전파")
        void enroll_userNotFound_propagatesException() {
            UUID userId = UUID.randomUUID();
            given(userLoader.loadForUpdateById(userId)).willThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."));

            assertThatThrownBy(() -> enrollUserUseCase.enroll(userId, consent(false, false)))
                    .isInstanceOf(UserNotInvalidException.class);

            then(userSaver).shouldHaveNoInteractions();
            then(userConsentHistorySaver).should(org.mockito.Mockito.never()).execute(anyList());
        }
    }
}
