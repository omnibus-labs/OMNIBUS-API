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

    /**
     * 문 주인이 받은 활동 알림 목록. 최근 순.
     *
     * <p>활동한 사람을 함께 읽는다. 목록에 이름과 프로필이 뜨는데 {@code open-in-view: false} 라 트랜잭션이 끝난 뒤에는
     * 지연 로딩이 끊긴다.
     *
     * <p>차단은 컬럼이 아니라 이 조회에서 거른다. 포스트잇·낙서를 받은 <b>뒤에</b> 차단하는 경우가 있어 남긴 시점에
     * 굳혀 두면 이미 쌓인 알림이 그대로 남는다. 노크({@code KnockRepository#findReceivedKnocks})와 같은 판정이다.
     *
     * <p>페이징에 fetch join 을 쓰므로 count 질의를 직접 적는다. 적지 않으면 Spring Data 가 fetch join 이 붙은
     * 문장으로 세려다 실패한다.
     */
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

    /**
     * MyDoor 뱃지에 뜨는 미읽음 수.
     *
     * <p>목록과 같은 조건 위에서 세야 한다. 뱃지에 1 이 떠 있는데 목록에는 아무것도 없으면 사용자가 뱃지를 지울 방법이
     * 없어진다. 차단·치움을 여기서도 그대로 건다.
     */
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

    /**
     * 아직 읽지 않은 알림을 한 문장으로 모두 읽음 처리한다.
     *
     * <p>세그먼트에 들어올 때마다 부르는 호출이라 행을 하나씩 올려 저장하면 목록 크기만큼 UPDATE 가 나간다.
     *
     * <p>{@code clearAutomatically} 를 걸지 않는다. 이 호출 뒤에 같은 트랜잭션에서 읽는 것이 없고, 비우면 앞서
     * 읽어 둔 엔티티가 준영속이 되어 지연 로딩이 끊긴다.
     *
     * <p>차단한 상대의 알림도 함께 읽음으로 바꾼다. 목록에서 이미 가려져 사용자가 열어 볼 방법이 없는데 미읽음으로
     * 남겨 두면 차단을 푼 순간 오래된 뱃지가 되살아난다.
     */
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

    /**
     * 삭제 대상 알림 한 건. 받는 사람으로 좁혀 읽는다.
     *
     * <p>id 만으로 읽고 나서 주인을 따지지 않는 것은 응답으로 남의 알림이 존재하는지 알려 주지 않기 위해서다.
     * 조회 자체를 좁혀 두면 「내 것이 아니다」와 「없다」가 같은 결과로 떨어진다.
     */
    Optional<DoorActivityNotification> findByIdAndRecipientId(UUID id, UUID recipientUserId);
}
