package umonaz.omnibus.notification.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.notification.rdb.entity.DoorActivityNotification;

public interface DoorActivityNotificationRepository extends JpaRepository<DoorActivityNotification, UUID> {

    @Query(
            value =
                    """
            select notification
            from DoorActivityNotification notification
            join fetch notification.actor actor
            left join fetch actor.image
            where notification.recipient.id = :recipientUserId
              and notification.dismissedAt is null
              and not exists (
                  select userBlock
                  from UserBlock userBlock
                  where userBlock.blocker.id = :recipientUserId
                    and userBlock.blocked.id = notification.actor.id
              )
            order by notification.createdAt desc
            """,
            countQuery =
                    """
            select count(notification)
            from DoorActivityNotification notification
            where notification.recipient.id = :recipientUserId
              and notification.dismissedAt is null
              and not exists (
                  select userBlock
                  from UserBlock userBlock
                  where userBlock.blocker.id = :recipientUserId
                    and userBlock.blocked.id = notification.actor.id
              )
            """)
    Page<DoorActivityNotification> findReceived(@Param("recipientUserId") UUID recipientUserId, Pageable pageable);

    @Query(
            value =
                    """
            select count(notification)
            from DoorActivityNotification notification
            where notification.recipient.id = :recipientUserId
              and notification.dismissedAt is null
              and notification.readAt is null
              and not exists (
                  select userBlock
                  from UserBlock userBlock
                  where userBlock.blocker.id = :recipientUserId
                    and userBlock.blocked.id = notification.actor.id
              )
            """)
    long countUnread(@Param("recipientUserId") UUID recipientUserId);

    @Modifying
    @Query(
            value =
                    """
            update DoorActivityNotification notification
            set notification.readAt = :now
            where notification.recipient.id = :recipientUserId
              and notification.dismissedAt is null
              and notification.readAt is null
            """)
    int markAllRead(@Param("recipientUserId") UUID recipientUserId, @Param("now") LocalDateTime now);

    Optional<DoorActivityNotification> findByIdAndRecipientId(UUID id, UUID recipientUserId);
}
