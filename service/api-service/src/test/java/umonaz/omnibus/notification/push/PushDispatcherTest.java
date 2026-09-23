package umonaz.omnibus.notification.push;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import umonaz.omnibus.client.fcm.FcmClient;
import umonaz.omnibus.client.fcm.FcmMessage;
import umonaz.omnibus.client.fcm.FcmSendResult;
import umonaz.omnibus.device.repository.DeviceTokenRepository;
import umonaz.omnibus.event.FlyerDeletedEvent;
import umonaz.omnibus.event.NewsPublishedEvent;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 「보낼지」와 「무엇을 지울지」를 고정한다.
 *
 * <p>알림함 레코드는 설정과 무관하게 이미 남아 있다. 여기서 틀리면 사용자가 끈 알림이 잠금화면에 뜨거나(설정 무시), 켠 알림이
 * 오지 않거나(매핑 오류), 차단한 사람 때문에 잠금화면이 울리거나(차단 무시), 멀쩡한 기기가 푸시 대상에서 영영 빠진다(토큰 오삭제).
 */
@DisplayName("PushDispatcher — 설정을 보고 FCM 푸시를 보낸다")
class PushDispatcherTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 9, 18);

    private UserRepository userRepository;
    private DeviceTokenRepository deviceTokenRepository;
    private UserBlockRepository userBlockRepository;
    private FcmClient fcmClient;
    private PushDispatcher pushDispatcher;

    private UUID recipientUserId;
    private UUID actorUserId;
    private UUID targetId;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        deviceTokenRepository = mock(DeviceTokenRepository.class);
        userBlockRepository = mock(UserBlockRepository.class);
        fcmClient = mock(FcmClient.class);
        pushDispatcher = new PushDispatcher(userRepository, deviceTokenRepository, userBlockRepository, fcmClient);

        recipientUserId = UUID.randomUUID();
        actorUserId = UUID.randomUUID();
        targetId = UUID.randomUUID();

        given(fcmClient.isEnabled()).willReturn(true);
        given(fcmClient.send(anyString(), any())).willReturn(FcmSendResult.SENT);
    }

    @Nested
    @DisplayName("한 사람에게 가는 알림")
    class ToRecipient {

        @ParameterizedTest(name = "{0}")
        @EnumSource(value = PushCategory.class, names = "NEWS", mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("설정이 켜져 있으면 그 사람의 기기마다 보낸다")
        void 설정_켜짐(final PushCategory category) {
            recipient(NotificationSetting.allEnabled());
            given(deviceTokenRepository.findTokensByUserId(recipientUserId)).willReturn(List.of("phone", "tablet"));

            pushDispatcher.onPushRequested(request(category));

            ArgumentCaptor<FcmMessage> captor = ArgumentCaptor.forClass(FcmMessage.class);
            verify(fcmClient).send(eq("phone"), captor.capture());
            verify(fcmClient).send(eq("tablet"), any());
            assertThat(captor.getValue().data())
                    .containsEntry("type", category.name())
                    .containsEntry("targetId", targetId.toString());
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(value = PushCategory.class, names = "NEWS", mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("그 종류의 설정만 꺼도 보내지 않는다 — 다른 설정이 켜져 있어도")
        void 설정_꺼짐(final PushCategory category) {
            recipient(settingWithout(category));

            pushDispatcher.onPushRequested(request(category));

            verify(deviceTokenRepository, never()).findTokensByUserId(any());
            verify(fcmClient, never()).send(anyString(), any());
        }

        @Test
        @DisplayName("설정이 통째로 비어 있는 예전 사용자에게는 보내지 않는다 — 켠 적이 없다")
        void 설정없는_사용자() {
            given(userRepository.findById(recipientUserId))
                    .willReturn(Optional.of(Users.builder().id(recipientUserId).build()));

            pushDispatcher.onPushRequested(request(PushCategory.NEW_POSTIT));

            verify(fcmClient, never()).send(anyString(), any());
        }

        @Test
        @DisplayName("그 사이 탈퇴한 사람에게는 보내지 않는다")
        void 탈퇴한_수신자() {
            given(userRepository.findById(recipientUserId)).willReturn(Optional.empty());

            pushDispatcher.onPushRequested(request(PushCategory.NEW_POSTIT));

            verify(fcmClient, never()).send(anyString(), any());
        }

        @Test
        @DisplayName("전단지 삭제 이벤트는 문 주인에게 FLYER_DELETED 로 보낸다")
        void 전단지_삭제() {
            recipient(NotificationSetting.allEnabled());
            given(deviceTokenRepository.findTokensByUserId(recipientUserId)).willReturn(List.of("phone"));

            pushDispatcher.onFlyerDeleted(flyerDeleted());

            ArgumentCaptor<FcmMessage> captor = ArgumentCaptor.forClass(FcmMessage.class);
            verify(fcmClient).send(eq("phone"), captor.capture());
            assertThat(captor.getValue().data())
                    .containsEntry("type", "FLYER_DELETED")
                    .containsEntry("targetId", targetId.toString());
        }
    }

    @Nested
    @DisplayName("차단")
    class Blocked {

        /**
         * 인연 요청은 차단한 상대도 보낼 수 있다(요청 경로가 차단을 보지 않는다). 그대로 두면 차단한 사람이 요청을 보낼 때마다 받는
         * 사람의 잠금화면이 울린다. 푸시는 사용자를 깨우는 채널이라, 차단이 막으려던 접촉이 여기서 가장 크게 새어 나간다.
         */
        @ParameterizedTest(name = "{0}")
        @EnumSource(value = PushCategory.class, names = "NEWS", mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("받는 사람이 차단한 상대가 일으킨 알림은 보내지 않는다")
        void 차단한_상대(final PushCategory category) {
            recipient(NotificationSetting.allEnabled());
            given(userBlockRepository.existsByBlockerIdAndBlockedId(recipientUserId, actorUserId))
                    .willReturn(true);

            pushDispatcher.onPushRequested(request(category));

            verify(deviceTokenRepository, never()).findTokensByUserId(any());
            verify(fcmClient, never()).send(anyString(), any());
        }

        @Test
        @DisplayName("전단지를 지운 사람을 차단했으면 전단지 알림도 보내지 않는다")
        void 전단지_지운사람_차단() {
            recipient(NotificationSetting.allEnabled());
            given(userBlockRepository.existsByBlockerIdAndBlockedId(recipientUserId, actorUserId))
                    .willReturn(true);

            pushDispatcher.onFlyerDeleted(flyerDeleted());

            verify(fcmClient, never()).send(anyString(), any());
        }

        @Test
        @DisplayName("일으킨 사람이 없는 알림은 차단을 보지 않는다")
        void 행위자없음() {
            recipient(NotificationSetting.allEnabled());
            given(deviceTokenRepository.findTokensByUserId(recipientUserId)).willReturn(List.of("phone"));

            pushDispatcher.onPushRequested(
                    new PushRequestedEvent(PushCategory.NEW_POSTIT, recipientUserId, null, targetId, null));

            verify(userBlockRepository, never()).existsByBlockerIdAndBlockedId(any(), any());
            verify(fcmClient).send(eq("phone"), any());
        }
    }

    @Nested
    @DisplayName("토큰 정리")
    class Cleanup {

        @Test
        @DisplayName("FCM 이 무효라고 답한 토큰만 지운다")
        void 무효토큰만() {
            recipient(NotificationSetting.allEnabled());
            given(deviceTokenRepository.findTokensByUserId(recipientUserId)).willReturn(List.of("dead", "alive"));
            given(fcmClient.send(eq("dead"), any())).willReturn(FcmSendResult.INVALID_TOKEN);

            pushDispatcher.onPushRequested(request(PushCategory.NEW_DOODLE));

            verify(deviceTokenRepository).deleteAllByTokenIn(List.of("dead"));
        }

        @Test
        @DisplayName("일시 실패한 토큰은 지우지 않는다 — 장애 한 번에 멀쩡한 기기가 푸시 대상에서 빠지면 안 된다")
        void 일시실패_보존() {
            recipient(NotificationSetting.allEnabled());
            given(deviceTokenRepository.findTokensByUserId(recipientUserId)).willReturn(List.of("phone"));
            given(fcmClient.send(eq("phone"), any())).willReturn(FcmSendResult.FAILED);

            pushDispatcher.onPushRequested(request(PushCategory.NEW_DOODLE));

            verify(deviceTokenRepository, never()).deleteAllByTokenIn(any());
        }

        @Test
        @DisplayName("FCM 자격증명이 없는 환경에서는 수신자도 토큰도 읽지 않는다")
        void 비활성() {
            given(fcmClient.isEnabled()).willReturn(false);

            pushDispatcher.onPushRequested(request(PushCategory.NEW_POSTIT));

            verify(userRepository, never()).findById(any());
            verify(fcmClient, never()).send(anyString(), any());
        }
    }

    @Nested
    @DisplayName("소식")
    class News {

        @ParameterizedTest(name = "{0} 게시 → 보낸다")
        @ValueSource(strings = {"08:00", "12:00", "20:59"})
        @DisplayName("낮에 게시한 소식은 이벤트 알림을 켠 사람 전원에게 보낸다")
        void 낮_게시(final String time) {
            given(deviceTokenRepository.findTokensOfEventSubscribers()).willReturn(List.of("a", "b"));

            pushDispatcher.onNewsPublished(new NewsPublishedEvent(targetId, "추석 연휴 안내", at(time)));

            verify(fcmClient).send(eq("a"), any());
            verify(fcmClient).send(eq("b"), any());
        }

        @ParameterizedTest(name = "{0} 게시 → 보내지 않는다")
        @ValueSource(strings = {"21:00", "23:30", "00:00", "07:59"})
        @DisplayName("밤 9시~아침 8시에 게시한 소식은 푸시하지 않는다 — 광고성 정보의 야간 전송은 별도 동의가 필요하다(정보통신망법 제50조)")
        void 야간_게시(final String time) {
            pushDispatcher.onNewsPublished(new NewsPublishedEvent(targetId, "추석 연휴 안내", at(time)));

            verify(deviceTokenRepository, never()).findTokensOfEventSubscribers();
            verify(fcmClient, never()).send(anyString(), any());
        }
    }

    @Nested
    @DisplayName("행위자 이름")
    class ActorName {

        @ParameterizedTest(name = "{0}")
        @EnumSource(
                value = PushCategory.class,
                names = {"INYEON_REQUEST", "INYEON_ACCEPTANCE", "KNOCK_VISIT_GRANTED"})
        @DisplayName("이름을 쓰는 종류는 발송 직전에 읽어 본문에 싣는다 — 커밋 뒤에 바뀐 이름도 따라간다")
        void 이름_조회(final PushCategory category) {
            recipient(NotificationSetting.allEnabled());
            given(deviceTokenRepository.findTokensByUserId(recipientUserId)).willReturn(List.of("phone"));
            given(userRepository.findNameById(actorUserId)).willReturn(Optional.of("지연"));

            pushDispatcher.onPushRequested(request(category));

            ArgumentCaptor<FcmMessage> captor = ArgumentCaptor.forClass(FcmMessage.class);
            verify(fcmClient).send(eq("phone"), captor.capture());
            assertThat(captor.getValue().body()).startsWith("지연님");
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(
                value = PushCategory.class,
                names = {"INYEON_REQUEST", "INYEON_ACCEPTANCE", "KNOCK_VISIT_GRANTED", "NEWS"},
                mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("이름을 쓰지 않는 종류는 이름을 읽지도 않는다 — 실을 일 없는 개인정보를 발송 경로에 들이지 않는다")
        void 이름_미조회(final PushCategory category) {
            recipient(NotificationSetting.allEnabled());
            given(deviceTokenRepository.findTokensByUserId(recipientUserId)).willReturn(List.of("phone"));

            pushDispatcher.onPushRequested(request(category));

            verify(userRepository, never()).findNameById(any());
        }

        @Test
        @DisplayName("그 사이 탈퇴해 이름을 찾지 못해도 푸시는 나간다 — 이름 하나 때문에 알림을 거르지 않는다")
        void 이름_없어도_발송() {
            recipient(NotificationSetting.allEnabled());
            given(deviceTokenRepository.findTokensByUserId(recipientUserId)).willReturn(List.of("phone"));
            given(userRepository.findNameById(actorUserId)).willReturn(Optional.empty());

            pushDispatcher.onPushRequested(request(PushCategory.INYEON_REQUEST));

            ArgumentCaptor<FcmMessage> captor = ArgumentCaptor.forClass(FcmMessage.class);
            verify(fcmClient).send(eq("phone"), captor.capture());
            assertThat(captor.getValue().body()).startsWith("상대님");
        }
    }

    private PushRequestedEvent request(final PushCategory category) {
        return new PushRequestedEvent(category, recipientUserId, actorUserId, targetId, null);
    }

    private FlyerDeletedEvent flyerDeleted() {
        return FlyerDeletedEvent.builder()
                .doorAdId(targetId)
                .doorId(UUID.randomUUID())
                .doorOwnerUserId(recipientUserId)
                .deletedByUserId(actorUserId)
                .deletedAt(TODAY.atTime(12, 0))
                .build();
    }

    private void recipient(final NotificationSetting notificationSetting) {
        Setting setting = Setting.createDefault();
        setting.setNotificationSetting(notificationSetting);
        given(userRepository.findById(recipientUserId))
                .willReturn(Optional.of(
                        Users.builder().id(recipientUserId).setting(setting).build()));
    }

    /** 전부 켠 설정에서 이 종류의 설정 하나만 끈다. 끈 설정이 정확히 그 종류를 막는지 보려는 것이다. */
    private static NotificationSetting settingWithout(final PushCategory category) {
        NotificationSetting setting = NotificationSetting.allEnabled();
        switch (category) {
            case NEW_POSTIT -> setting.setNewPostit(false);
            case NEW_DOODLE -> setting.setNewDoodle(false);
            case INYEON_REQUEST -> setting.setInyeonRequest(false);
            case INYEON_ACCEPTANCE -> setting.setInyeonAcceptance(false);
            case FLYER_DELETED -> setting.setFlyerDeleted(false);
            case KNOCK_RECEIVED -> setting.setKnockReceived(false);
            case KNOCK_VISIT_GRANTED -> setting.setKnockVisitGranted(false);
            case NEWS -> setting.setEventNoti(false);
        }
        return setting;
    }

    private static LocalDateTime at(final String time) {
        return TODAY.atTime(LocalTime.parse(time));
    }
}
