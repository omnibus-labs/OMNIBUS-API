package umonaz.omnibus.event;

import java.util.UUID;
import umonaz.omnibus.event.common.Event;

/**
 * 한 사람에게 시스템 푸시를 보내 달라는 요청.
 *
 * <p>알림을 만든 흐름은 이 이벤트를 발행하는 데서 끝난다. 받는 사람의 설정을 보고 실제로 보낼지는 커밋 뒤 받는 쪽이 정한다.
 * 발행 시점에 설정을 읽지 않는 것은 두 가지 때문이다. 포스트잇 저장 같은 업무 트랜잭션에서 받는 사람의 {@code Users} 를 한 번
 * 더 읽지 않아도 되고, 커밋과 발송 사이에 사용자가 설정을 끈 경우도 따라간다.
 *
 * @param category 푸시 종류. 받는 사람의 어느 설정을 볼지 정한다
 * @param recipientUserId 받는 사람
 * @param actorUserId 알림을 일으킨 사람. 받는 사람이 이 사람을 차단했으면 보내지 않는다. 일으킨 사람이 없는 알림은 {@code null}
 * @param targetId 알림이 가리키는 대상(포스트잇·낙서 이미지·인연·전단지 id)
 * @param notificationId 앱 알림함의 레코드 id. 알림함 레코드가 없는 종류는 {@code null}
 */
public record PushRequestedEvent(
        PushCategory category, UUID recipientUserId, UUID actorUserId, UUID targetId, UUID notificationId)
        implements Event {}
