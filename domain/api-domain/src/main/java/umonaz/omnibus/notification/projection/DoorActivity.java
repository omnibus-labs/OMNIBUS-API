package umonaz.omnibus.notification.projection;

import java.sql.Timestamp;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.notification.rdb.entity.DoorActivityNotification;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 알림함에 뜨는 문 활동 한 줄.
 *
 * <p>엔티티를 컨트롤러까지 올리지 않는다. {@code open-in-view: false} 라 트랜잭션이 끝난 뒤 LAZY 연관(활동한 사람의
 * 프로필 이미지)을 건드리면 응답을 만드는 시점에 터진다.
 *
 * <p>노크({@code KnockNotification})와 같은 평면 스키마다. 알림 페이지가 활동·소식·노크를 한 화면에서 그리므로
 * 「누가 · 무엇을 · 언제」의 모양이 서로 어긋나면 클라이언트가 탭마다 다른 모델을 두게 된다.
 *
 * @param notificationId 알림 id. 삭제 API 의 경로 값이다
 * @param actorUserId 활동한 사람의 id
 * @param actorName 활동한 사람의 이름. 누가 남겼는지 알아야 하는 목록이라 마스킹하지 않는다
 * @param actorUserCode 회원가입 고유번호
 * @param actorProfileImageUrl 프로필 이미지 URL. 설정하지 않았으면 없다
 * @param activityType 활동 종류. {@code relatedEntityId} 가 무엇을 가리키는지도 이 값이 정한다
 * @param relatedEntityId 딥링크 대상 id. 대상이 이미 지워졌으면 값은 남아 있어도 열리지 않을 수 있다
 * @param occurredAt 활동이 일어난 시각
 * @param read 문 주인이 이미 읽었는지
 */
public record DoorActivity(
        UUID notificationId,
        UUID actorUserId,
        String actorName,
        String actorUserCode,
        String actorProfileImageUrl,
        DoorActivityType activityType,
        UUID relatedEntityId,
        Timestamp occurredAt,
        boolean read) {

    public static DoorActivity of(final DoorActivityNotification notification) {
        final Users actor = notification.getActor();
        return new DoorActivity(
                notification.getId(),
                actor.getId(),
                actor.getName(),
                actor.getUserCode(),
                Objects.isNull(actor.getImage()) ? null : actor.getImage().getFullURI(),
                notification.getActivityType(),
                notification.getRelatedEntityId(),
                notification.getCreatedAt(),
                notification.isRead());
    }
}
