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

/**
 * 문 활동 알림 한 건. 다른 사용자가 내 문에 포스트잇을 붙이거나 낙서를 남긴 사실을 담는다.
 *
 * <p>포스트잇 행을 그대로 알림으로 쓰지 않고 표를 따로 둔다. 이유는 두 가지다.
 *
 * <ul>
 *   <li><b>낙서에는 대응하는 행이 없다.</b> 낙서는 문의 자산 한 칸을 갈아 끼우는 방식이라
 *       ({@code Door#changeDoodleImage}) 「누가 언제 남겼다」는 사건이 어디에도 남지 않는다.
 *   <li><b>읽음·삭제는 받는 사람 쪽 상태다.</b> 포스트잇을 지웠다고 알림까지 사라지면 안 되고,
 *       알림을 치웠다고 문에 붙은 포스트잇이 떨어지면 안 된다. 두 수명은 처음부터 다르다.
 * </ul>
 *
 * <p>노크({@code Knock})와 같은 inbox 규칙을 쓴다 — 목록·미읽음 수·일괄 읽음·개별 삭제. 다만 노크는 기한이 있어
 * 시간이 지나면 목록에서 빠지고, 이쪽은 기한이 없다. 문에 남은 흔적은 만료되지 않기 때문이다.
 *
 * <p>삭제는 행을 지우지 않고 {@link #dismissedAt} 만 찍는다. 하드 딜리트로 두면 「이미 알림을 만들었는가」를
 * 알 수 없어, 같은 사건으로 알림이 다시 만들어질 여지가 생긴다.
 */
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

    /** 알림을 받는 사람. 활동이 일어난 문의 주인이다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "recipient_user_id", referencedColumnName = "id", nullable = false)
    private Users recipient;

    /** 활동을 한 사람. 목록에 이름과 프로필이 뜨는 쪽이다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "actor_user_id", referencedColumnName = "id", nullable = false)
    private Users actor;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", length = 20, nullable = false)
    private DoorActivityType activityType;

    /**
     * 알림이 가리키는 대상 id. 포스트잇 알림이면 포스트잇 id, 낙서 알림이면 낙서 이미지(asset) id.
     *
     * <p>외래 키를 걸지 않는다. 가리키는 표가 종류마다 다르기도 하고, 포스트잇은 완전 삭제가 있고 낙서 이미지는
     * 교체될 때 회수 대상이 되어 <b>대상이 먼저 사라질 수 있기</b> 때문이다. 알림은 「그런 일이 있었다」는 기록이라
     * 대상이 사라져도 남는다. 클라이언트는 딥링크를 열었을 때 대상이 없을 수 있다는 전제로 동작해야 한다.
     */
    @Column(name = "related_entity_id")
    private UUID relatedEntityId;

    /** 문 주인이 이 알림을 읽은 시각. 미읽음 수는 이 값이 없는 행을 센다. */
    @Column(name = "read_at")
    private LocalDateTime readAt;

    /** 문 주인이 알림함에서 치운 시각. 목록·미읽음 수 양쪽에서 빠진다. */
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

    /** 알림함에서 치운다. 이미 치운 알림에 다시 불러도 처음 치운 시각을 유지한다. */
    public void dismiss(final LocalDateTime now) {
        if (Objects.isNull(this.dismissedAt)) {
            this.dismissedAt = now;
        }
    }
}
