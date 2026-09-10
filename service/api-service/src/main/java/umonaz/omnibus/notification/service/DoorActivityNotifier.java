package umonaz.omnibus.notification.service;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.notification.rdb.entity.DoorActivityNotification;
import umonaz.omnibus.notification.repository.DoorActivityNotificationRepository;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 문에서 일어난 활동을 문 주인의 알림함에 적고, 시스템 푸시를 요청한다.
 *
 * <p>알림함 기록은 이벤트로 흘리지 않고 활동을 만드는 흐름 안에서 그대로 부른다. 알림은 활동과 <b>같은 트랜잭션</b>에 있어야
 * 하기 때문이다. 비동기로 빼면 포스트잇은 붙었는데 알림은 없는 상태가 생기고, 그것을 되살리려면 결국 「빠진 알림을 찾아
 * 채우는」 보정이 하나 더 필요해진다. 알림 저장은 INSERT 한 번이라 활동 경로에 얹어도 눈에 띄는 비용이 아니다.
 *
 * <p>푸시는 반대로 <b>요청만</b> 남긴다. 사용자의 알림 설정을 보고 실제로 보낼지는 커밋 뒤 {@code PushDispatcher} 가 정한다.
 * 알림함 레코드는 설정과 무관하게 항상 남고 설정은 OS 알림을 보낼지만 가르므로, 두 판단을 한 곳에 두면 「푸시를 껐더니 앱 안의
 * 알림함도 비었다」가 된다. 푸시에는 이 레코드의 id 를 실어, 앱이 탭한 알림을 알림함에서 찾을 수 있게 한다.
 */
@Component
@RequiredArgsConstructor
public class DoorActivityNotifier {

    private final DoorActivityNotificationRepository doorActivityNotificationRepository;
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;

    /** 다른 사용자가 문에 포스트잇을 붙였다. */
    public void notifyPostIt(final UUID doorOwnerUserId, final UUID authorUserId, final UUID postItId) {
        record(doorOwnerUserId, authorUserId, DoorActivityType.NEW_POSTIT, postItId);
    }

    /** 다른 사용자가 문에 낙서를 남겼다. 관련 id 는 저장된 낙서 이미지(asset) id 다. */
    public void notifyDoodle(final UUID doorOwnerUserId, final UUID uploaderUserId, final UUID doodleAssetId) {
        record(doorOwnerUserId, uploaderUserId, DoorActivityType.NEW_DOODLE, doodleAssetId);
    }

    /**
     * 알림 한 줄을 적고 푸시를 요청한다.
     *
     * <p>자기 문에 자기가 남긴 것은 적지 않는다. MY DOOR 에서 내가 쓴 포스트잇과 내가 그린 낙서까지 알림함에 쌓이면
     * 뱃지가 자기 활동으로 채워져 남이 남긴 것을 덮는다. 푸시도 같은 조건을 따른다 — 알림함에 없는 알림이 잠금화면에만 뜨면
     * 눌러도 찾을 곳이 없다.
     *
     * <p>주인이 없는 문도 건너뛴다. 온보딩이 끝나지 않아 문에 사용자가 붙지 않은 경우로, 받을 사람이 없다.
     *
     * <p>사용자를 조회하지 않고 참조만 얻는다. 저장에 필요한 것은 외래 키 값뿐이라 여기서 한 번 더 읽을 이유가 없다.
     * 두 id 모두 활동을 만드는 쪽이 이미 존재를 확인한 사용자다.
     */
    private void record(
            final UUID recipientUserId,
            final UUID actorUserId,
            final DoorActivityType activityType,
            final UUID relatedEntityId) {
        if (Objects.isNull(recipientUserId) || recipientUserId.equals(actorUserId)) {
            return;
        }

        final DoorActivityNotification saved = doorActivityNotificationRepository.save(DoorActivityNotification.of(
                userRepository.getReferenceById(recipientUserId),
                userRepository.getReferenceById(actorUserId),
                activityType,
                relatedEntityId));

        eventPublisher.publish(new PushRequestedEvent(
                pushCategory(activityType), recipientUserId, actorUserId, relatedEntityId, saved.getId()));
    }

    private static PushCategory pushCategory(final DoorActivityType activityType) {
        return switch (activityType) {
            case NEW_POSTIT -> PushCategory.NEW_POSTIT;
            case NEW_DOODLE -> PushCategory.NEW_DOODLE;
        };
    }
}
