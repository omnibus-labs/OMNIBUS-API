package umonaz.omnibus.notification.push;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.client.fcm.FcmClient;
import umonaz.omnibus.client.fcm.FcmMessage;
import umonaz.omnibus.client.fcm.FcmSendResult;
import umonaz.omnibus.device.repository.DeviceTokenRepository;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.notification.rdb.entity.DoorActivityNotification;
import umonaz.omnibus.notification.repository.DoorActivityNotificationRepository;
import umonaz.omnibus.notification.service.DoorActivityNotifier;
import umonaz.omnibus.postit.adapter.PostItJpaSaver;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.entitlement.CreditBasedOwnerOnlyEntitlement;
import umonaz.omnibus.postit.facade.OwnerOnlyEntitlementFacade;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.usecase.RegisterPostItUseCase;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.adapter.UserJpaLoader;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.repository.UserRepository;

@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({
    RegisterPostItUseCase.class,
    PostItAttachQuota.class,
    DoorActivityNotifier.class,
    OwnerOnlyVisibilityValidator.class,
    OwnerOnlyEntitlementFacade.class,
    CreditBasedOwnerOnlyEntitlement.class,
    PostItJpaSaver.class,
    UserJpaLoader.class,
    EventPublisher.class,
    PushDispatcher.class
})
@DisplayName("푸시 파이프라인 — 포스트잇 저장부터 FCM 호출까지")
class PushPipelineIntegrationTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    @EnableAsync
    static class TestConfig {}

    private static final long ASYNC_TIMEOUT_MILLIS = 5_000;

    private static final long QUIET_PERIOD_MILLIS = 1_500;

    @Autowired
    private RegisterPostItUseCase registerPostItUseCase;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeviceTokenRepository deviceTokenRepository;

    @Autowired
    private DoorActivityNotificationRepository doorActivityNotificationRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoBean
    private FcmClient fcmClient;

    @MockitoBean
    private RelationLoader relationLoader;

    @MockitoBean
    private RewardedAdVerificationGuard rewardedAdVerificationGuard;

    private TransactionTemplate transaction;
    private UUID authorId;
    private UUID ownerId;
    private String ownerDeviceToken;

    @BeforeEach
    void setUp() {
        transaction = new TransactionTemplate(transactionManager);

        authorId = userRepository
                .save(newUser("작성자", NotificationSetting.allEnabled()))
                .getId();
        ownerId = userRepository
                .save(newUser("문주인", NotificationSetting.allEnabled()).toBuilder()
                        .door(Door.builder().build())
                        .build())
                .getId();
        ownerDeviceToken = "owner-device-" + UUID.randomUUID();
        transaction.executeWithoutResult(status -> deviceTokenRepository.register(
                UUID.randomUUID(), ownerId, ownerDeviceToken, "ANDROID", LocalDateTime.now()));

        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(false);
        given(fcmClient.isEnabled()).willReturn(true);
        given(fcmClient.send(anyString(), any())).willReturn(FcmSendResult.SENT);
    }

    @Test
    @DisplayName("포스트잇 저장이 커밋되면 문 주인의 기기로 NEW_POSTIT 이 나가고, 알림함 레코드 id 가 함께 실린다")
    void 커밋되면_발송() {
        registerPostItUseCase.register(authorId, ownerId, publicPostIt());

        ArgumentCaptor<FcmMessage> captor = ArgumentCaptor.forClass(FcmMessage.class);
        verify(fcmClient, timeout(ASYNC_TIMEOUT_MILLIS)).send(eq(ownerDeviceToken), captor.capture());
        assertThat(captor.getValue().data())
                .containsEntry("type", "NEW_POSTIT")
                .containsEntry(
                        "notificationId",
                        ownerNotifications().getFirst().getId().toString());
    }

    @Test
    @DisplayName("같은 트랜잭션이 롤백되면 알림함도 푸시도 없다 — 롤백된 포스트잇의 알림이 잠금화면에 뜨면 안 된다")
    void 롤백되면_발송없음() {
        transaction.executeWithoutResult(status -> {
            registerPostItUseCase.register(authorId, ownerId, publicPostIt());
            status.setRollbackOnly();
        });

        verify(fcmClient, after(QUIET_PERIOD_MILLIS).never()).send(anyString(), any());
        assertThat(ownerNotifications()).isEmpty();
    }

    @Test
    @DisplayName("문 주인이 포스트잇 알림을 꺼 두었으면 푸시는 없고 알림함 레코드는 남는다")
    void 설정꺼짐_알림함만() {
        transaction.executeWithoutResult(status -> {
            Users owner = userRepository.findById(ownerId).orElseThrow();
            owner.requireSetting().getNotificationSetting().setNewPostit(false);
        });

        registerPostItUseCase.register(authorId, ownerId, publicPostIt());

        verify(fcmClient, after(QUIET_PERIOD_MILLIS).never()).send(anyString(), any());
        assertThat(ownerNotifications()).hasSize(1);
    }

    @Test
    @DisplayName("FCM 이 무효라고 답한 토큰은 발송 스레드에서 DB 에서 지워진다")
    void 무효토큰_삭제() throws InterruptedException {
        given(fcmClient.send(eq(ownerDeviceToken), any())).willReturn(FcmSendResult.INVALID_TOKEN);

        registerPostItUseCase.register(authorId, ownerId, publicPostIt());

        assertThat(awaitTokensOf(ownerId)).isEmpty();
    }

    private List<DoorActivityNotification> ownerNotifications() {
        return doorActivityNotificationRepository.findAll().stream()
                .filter(notification -> notification.getRecipient().getId().equals(ownerId))
                .toList();
    }

    private List<String> awaitTokensOf(final UUID userId) throws InterruptedException {
        final long deadline = System.currentTimeMillis() + ASYNC_TIMEOUT_MILLIS;
        List<String> tokens = deviceTokenRepository.findTokensByUserId(userId);
        while (!tokens.isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(100);
            tokens = deviceTokenRepository.findTokensByUserId(userId);
        }
        return tokens;
    }

    private static PostItCommand publicPostIt() {
        return PostItCommand.builder()
                .message("잘 지내나요")
                .color(Color.PINK)
                .positionParam(PositionParam.builder().dx(0.3).dy(0.5).build())
                .visibleToPublic(true)
                .build();
    }

    private static Users newUser(final String name, final NotificationSetting notificationSetting) {
        Setting setting = Setting.createDefault();
        setting.setNotificationSetting(notificationSetting);
        return Users.builder()
                .name(name)
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .userCode(UUID.randomUUID().toString().substring(0, 8))
                .setting(setting)
                .build();
    }
}
