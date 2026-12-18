package umonaz.omnibus.notification.facade;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.notification.exception.DoorActivityNotFoundException;
import umonaz.omnibus.notification.projection.DoorActivity;
import umonaz.omnibus.notification.repository.DoorActivityNotificationRepository;
import umonaz.omnibus.utils.KstTime;

@Service
@RequiredArgsConstructor
public class DoorActivityFacade {

    private final DoorActivityNotificationRepository doorActivityNotificationRepository;

    @Transactional(readOnly = true)
    public Page<DoorActivity> findReceived(final UUID recipientUserId, final Pageable pageable) {
        return doorActivityNotificationRepository
                .findReceived(recipientUserId, pageable)
                .map(DoorActivity::of);
    }

    @Transactional(readOnly = true)
    public long countUnread(final UUID recipientUserId) {
        return doorActivityNotificationRepository.countUnread(recipientUserId);
    }

    @Transactional
    public int markAllRead(final UUID recipientUserId) {
        return doorActivityNotificationRepository.markAllRead(recipientUserId, now());
    }

    @Transactional
    public void dismiss(final UUID recipientUserId, final UUID notificationId) {
        doorActivityNotificationRepository
                .findByIdAndRecipientId(notificationId, recipientUserId)
                .orElseThrow(DoorActivityNotFoundException::new)
                .dismiss(now());
    }

    private LocalDateTime now() {
        return LocalDateTime.now(KstTime.ZONE);
    }
}
