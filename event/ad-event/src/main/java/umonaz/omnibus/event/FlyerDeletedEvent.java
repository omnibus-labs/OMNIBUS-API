package umonaz.omnibus.event;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.event.common.Event;

/**
 * 문에 붙어 있던 전단지가 지워졌다는 사실.
 *
 * <p>문 주인에게 「전단지 사라짐」을 알리기 위한 이벤트다. 이 저장소에는 아직 알림을 실제로 내보내는 경로가
 * 없다(푸시 클라이언트도, 알림 테이블도 없다). {@code NotificationSetting.flyerDeleted} 는 사용자가 켜고 끄는
 * 설정값으로만 존재한다.
 *
 * <p>그래서 발행까지만 해 둔다. 알림 인프라가 생기면 이 이벤트를 받는 리스너 하나를 붙이는 것으로 끝나고,
 * 삭제 유스케이스는 손대지 않는다. 발행 시점에 이미 문 주인의 수신 설정을 확인하므로, 리스너는 「보낼지」가
 * 아니라 「어떻게 보낼지」만 정하면 된다.
 *
 * <p>문 주인이 자기 문의 전단지를 직접 지운 경우에는 발행하지 않는다. 자기가 한 일을 자기에게 알리지 않는다.
 *
 * @param doorAdId 지워진 전단지
 * @param doorId 전단지가 붙어 있던 문
 * @param doorOwnerUserId 알림을 받을 문 주인
 * @param deletedByUserId 지운 사람
 * @param deletedAt 지운 시각
 */
@Builder
public record FlyerDeletedEvent(
        UUID doorAdId, UUID doorId, UUID doorOwnerUserId, UUID deletedByUserId, LocalDateTime deletedAt)
        implements Event {}
