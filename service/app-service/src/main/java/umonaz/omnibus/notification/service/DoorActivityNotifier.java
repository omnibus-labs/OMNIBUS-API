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

@Component
@RequiredArgsConstructor
public class DoorActivityNotifier {

    private final DoorActivityNotificationRepository doorActivityNotificationRepository;
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;

    public void notifyPostIt(final UUID doorOwnerUserId, final UUID authorUserId, final UUID postItId) {
        record(doorOwnerUserId, authorUserId, DoorActivityType.NEW_POSTIT, postItId);
    }

    public void notifyDoodle(final UUID doorOwnerUserId, final UUID uploaderUserId, final UUID doodleAssetId) {
        record(doorOwnerUserId, uploaderUserId, DoorActivityType.NEW_DOODLE, doodleAssetId);
    }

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
