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

/**
 * 알림 페이지 「활동 탭 > 포스트잇·낙서」 세그먼트가 쓰는 조회·상태 변경.
 *
 * <p>알림을 <b>만드는</b> 쪽은 여기 없다. 생성은 포스트잇·낙서를 저장하는 흐름 안에서
 * {@code DoorActivityNotifier} 가 같은 트랜잭션으로 처리한다. 만드는 경로와 읽는 경로를 갈라 두면 알림함이
 * 스스로 알림을 만들어 내는 API 를 열지 않아도 된다.
 */
@Service
@RequiredArgsConstructor
public class DoorActivityFacade {

    private final DoorActivityNotificationRepository doorActivityNotificationRepository;

    /** 문 주인이 받은 활동 알림 목록. 최근 순이며 치운 알림과 차단한 상대의 알림은 빠진다. */
    @Transactional(readOnly = true)
    public Page<DoorActivity> findReceived(final UUID recipientUserId, final Pageable pageable) {
        return doorActivityNotificationRepository
                .findReceived(recipientUserId, pageable)
                .map(DoorActivity::of);
    }

    /** MyDoor 뱃지에 뜨는 미읽음 수. 목록과 같은 조건 위에서 센다. */
    @Transactional(readOnly = true)
    public long countUnread(final UUID recipientUserId) {
        return doorActivityNotificationRepository.countUnread(recipientUserId);
    }

    /** 세그먼트에 들어올 때 부르는 일괄 읽음. 실제로 읽음으로 바뀐 건수를 돌려준다. */
    @Transactional
    public int markAllRead(final UUID recipientUserId) {
        return doorActivityNotificationRepository.markAllRead(recipientUserId, now());
    }

    /**
     * 알림 하나를 알림함에서 치운다. 문에 붙은 포스트잇이나 낙서는 그대로 둔다.
     *
     * <p>받는 사람으로 좁혀 읽으므로 남의 알림 id 를 넣어도 「없다」와 같은 답이 나간다.
     */
    @Transactional
    public void dismiss(final UUID recipientUserId, final UUID notificationId) {
        doorActivityNotificationRepository
                .findByIdAndRecipientId(notificationId, recipientUserId)
                .orElseThrow(DoorActivityNotFoundException::new)
                .dismiss(now());
    }

    /** 읽음·치움 시각의 기준. 응답에 적히는 모든 시각과 같은 KST 벽시계로 남긴다. */
    private LocalDateTime now() {
        return LocalDateTime.now(KstTime.ZONE);
    }
}
