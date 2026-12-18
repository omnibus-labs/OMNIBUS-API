package umonaz.omnibus.notification.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.users.domain.model.entity.Users;

@Entity
@Table(name = "door_activity_notifications", schema = "omnibus")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 20)
@Builder(toBuilder = true)
public class DoorActivityNotification extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "door_activity_notification_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "recipient_user_id", referencedColumnName = "id", nullable = false)
    private Users recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "actor_user_id", referencedColumnName = "id", nullable = false)
    private Users actor;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", length = 20, nullable = false)
    private DoorActivityType activityType;

    @Column(name = "related_entity_id")
    private UUID relatedEntityId;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "dismissed_at")
    private LocalDateTime dismissedAt;

    public static DoorActivityNotification of(
            final Users recipient, final Users actor, final DoorActivityType activityType, final UUID relatedEntityId) {
        return DoorActivityNotification.builder()
                .recipient(recipient)
                .actor(actor)
                .activityType(activityType)
                .relatedEntityId(relatedEntityId)
                .build();
    }

    public boolean isRead() {
        return Objects.nonNull(readAt);
    }

    public void dismiss(final LocalDateTime now) {
        if (Objects.isNull(this.dismissedAt)) {
            this.dismissedAt = now;
        }
    }
}
