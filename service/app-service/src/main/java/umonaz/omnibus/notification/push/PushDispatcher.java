package umonaz.omnibus.notification.push;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import umonaz.omnibus.client.fcm.FcmClient;
import umonaz.omnibus.client.fcm.FcmMessage;
import umonaz.omnibus.client.fcm.FcmSendResult;
import umonaz.omnibus.device.repository.DeviceTokenRepository;
import umonaz.omnibus.event.FlyerDeletedEvent;
import umonaz.omnibus.event.NewsPublishedEvent;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;
import umonaz.omnibus.users.repository.UserRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class PushDispatcher {

    private static final LocalTime NIGHT_START = LocalTime.of(21, 0);

    private static final LocalTime NIGHT_END = LocalTime.of(8, 0);

    private final UserRepository userRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final UserBlockRepository userBlockRepository;
    private final FcmClient fcmClient;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onPushRequested(final PushRequestedEvent event) {
        if (!fcmClient.isEnabled()) {
            return;
        }
        final boolean allowed = userRepository
                .findById(event.recipientUserId())
                .map(recipient -> allows(recipient.requireSetting().getNotificationSetting(), event.category()))
                .orElse(false);
        if (!allowed || blockedByRecipient(event)) {
            return;
        }
        send(
                deviceTokenRepository.findTokensByUserId(event.recipientUserId()),
                PushMessages.of(event.category(), event.targetId(), event.notificationId(), actorName(event)));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onFlyerDeleted(final FlyerDeletedEvent event) {
        onPushRequested(new PushRequestedEvent(
                PushCategory.FLYER_DELETED, event.doorOwnerUserId(), event.deletedByUserId(), event.doorAdId(), null));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onNewsPublished(final NewsPublishedEvent event) {
        if (!fcmClient.isEnabled()) {
            return;
        }
        if (isNight(event.publishedAt())) {
            log.info("[Push] 야간에 게시된 소식이라 푸시하지 않습니다. newsId={} publishedAt={}", event.newsId(), event.publishedAt());
            return;
        }
        send(deviceTokenRepository.findTokensOfEventSubscribers(), PushMessages.news(event.newsId(), event.title()));
    }

    private void send(final List<String> tokens, final FcmMessage message) {
        final List<String> invalidTokens = tokens.stream()
                .filter(token -> fcmClient.send(token, message) == FcmSendResult.INVALID_TOKEN)
                .toList();
        if (!invalidTokens.isEmpty()) {
            deviceTokenRepository.deleteAllByTokenIn(invalidTokens);
        }
    }

    private String actorName(final PushRequestedEvent event) {
        if (!PushMessages.needsActorName(event.category()) || Objects.isNull(event.actorUserId())) {
            return null;
        }
        return userRepository.findNameById(event.actorUserId()).orElse(null);
    }

    private boolean blockedByRecipient(final PushRequestedEvent event) {
        return Objects.nonNull(event.actorUserId())
                && userBlockRepository.existsByBlockerIdAndBlockedId(event.recipientUserId(), event.actorUserId());
    }

    private static boolean allows(final NotificationSetting setting, final PushCategory category) {
        return Boolean.TRUE.equals(
                switch (category) {
                    case NEW_POSTIT -> setting.getNewPostit();
                    case NEW_DOODLE -> setting.getNewDoodle();
                    case INYEON_REQUEST -> setting.getInyeonRequest();
                    case INYEON_ACCEPTANCE -> setting.getInyeonAcceptance();
                    case FLYER_DELETED -> setting.getFlyerDeleted();
                    case KNOCK_RECEIVED -> setting.getKnockReceived();
                    case KNOCK_VISIT_GRANTED -> setting.getKnockVisitGranted();
                    case NEWS -> setting.getEventNoti();
                });
    }

    private static boolean isNight(final LocalDateTime at) {
        final LocalTime time = at.toLocalTime();
        return !time.isBefore(NIGHT_START) || time.isBefore(NIGHT_END);
    }
}
