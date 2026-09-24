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

/**
 * 알림을 만든 흐름이 커밋된 뒤, 받는 사람의 설정을 보고 FCM 시스템 푸시를 보낸다.
 *
 * <p><b>알림함과 푸시는 따로 간다.</b> 알림함 레코드는 설정과 무관하게 업무 트랜잭션 안에서 이미 남았다. 여기서는 OS 알림을
 * 보낼지만 가른다. 두 판단을 한 곳에 두면 「푸시를 껐더니 앱 안의 알림함도 비었다」가 된다.
 *
 * <p><b>커밋 뒤, 별도 스레드에서</b> 돈다. 커밋 전에 보내면 롤백된 포스트잇의 알림이 잠금화면에 뜨고, 같은 스레드에서 보내면
 * FCM 이 느릴 때 포스트잇 저장 응답이 그만큼 늦어진다. 발송 실패는 여기서 끝난다 — 이미 커밋된 업무를 되돌릴 수 없고,
 * 알림은 알림함에 남아 있다.
 *
 * <p>ponytail: 토큰마다 순서대로 보낸다. 사용자당 토큰이 5개 이하라 한 사람에게는 충분하고, 소식처럼 전원에게 가는 경우만
 * 사용자 수에 비례해 길어진다. 느려지면 가상 스레드로 병렬 발송하거나 FCM 토픽 구독으로 옮긴다.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PushDispatcher {

    /** 광고성 정보의 야간 전송 제한 시작(21시). 정보통신망법 제50조 ③ — 이 시간대는 별도 동의가 있어야 보낼 수 있다. */
    private static final LocalTime NIGHT_START = LocalTime.of(21, 0);

    /** 야간 전송 제한 끝(다음 날 8시). */
    private static final LocalTime NIGHT_END = LocalTime.of(8, 0);

    private final UserRepository userRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final UserBlockRepository userBlockRepository;
    private final FcmClient fcmClient;

    /**
     * 한 사람에게 보낸다. 받는 사람이 그 종류의 설정을 켜 두었고, 알림을 일으킨 사람을 차단하지 않았을 때만 보낸다.
     *
     * <p>설정이 통째로 비어 있는 예전 사용자는 {@code requireSetting} 이 전부 꺼진 값으로 채운다. 켠 적이 없으니 보내지 않는다.
     * 그 사이 탈퇴한 사람은 행이 없어 건너뛴다.
     *
     * <p>차단은 여기서 한 번 더 본다. 인연 요청은 요청 경로가 차단을 보지 않아 차단한 상대도 보낼 수 있고, 차단은 알림을 받은
     * 뒤에도 걸 수 있다. 푸시는 사용자를 깨우는 채널이라 차단이 막으려던 접촉이 여기서 가장 크게 새어 나간다. 알림함 쪽 규칙은
     * 건드리지 않는다 — 여기서 막는 것은 잠금화면을 울리는 일뿐이다.
     */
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

    /**
     * 전단지가 지워졌다. 삭제 유스케이스가 문 주인의 설정과 「주인이 직접 지웠는가」를 이미 보고 발행한 이벤트다.
     *
     * <p>설정은 여기서 한 번 더 본다. 발행과 발송 사이에 사용자가 설정을 끌 수 있고, 판정이 {@link #onPushRequested} 한 곳에
     * 모이면 종류가 늘어도 규칙이 갈라지지 않는다. 지운 사람이 알림을 일으킨 사람이다.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onFlyerDeleted(final FlyerDeletedEvent event) {
        onPushRequested(new PushRequestedEvent(
                PushCategory.FLYER_DELETED, event.doorOwnerUserId(), event.deletedByUserId(), event.doorAdId(), null));
    }

    /**
     * 소식을 이벤트 알림을 켠 사용자 전원에게 보낸다.
     *
     * <p>{@code eventNoti} 는 가입 때 마케팅 수신 동의로 채워지는 값이라 이 푸시는 광고성 정보로 본다. 밤 9시부터 아침 8시
     * 사이에 게시하면 보내지 않고 알림함에만 남긴다. 게시는 한 번뿐이라 아침에 다시 보내 주지 않는다 — 운영자는 낮에 게시한다.
     */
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

    /** 토큰마다 보내고, FCM 이 더는 쓸 수 없다고 답한 토큰만 지운다. 일시 실패한 토큰은 남긴다. */
    private void send(final List<String> tokens, final FcmMessage message) {
        final List<String> invalidTokens = tokens.stream()
                .filter(token -> fcmClient.send(token, message) == FcmSendResult.INVALID_TOKEN)
                .toList();
        if (!invalidTokens.isEmpty()) {
            deviceTokenRepository.deleteAllByTokenIn(invalidTokens);
        }
    }

    /**
     * 문구에 실을 행위자 이름. 이름을 쓰는 종류만 읽는다.
     *
     * <p>이벤트에 이름을 싣지 않고 여기서 읽는다. 인연 신청·노크 저장 같은 업무 트랜잭션에 조회를 하나 더 얹지 않기 위해서다.
     * 발송은 커밋 뒤 별도 스레드라 여기서 읽어도 사용자를 기다리게 하지 않고, 커밋과 발송 사이에 바뀐 이름도 따라간다.
     *
     * <p>이름이 없으면 {@code null} 로 둔다. 문구를 만드는 쪽이 기본 문구로 대체한다 — 이름 하나 때문에 알림을 통째로 거르지는 않는다.
     */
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
