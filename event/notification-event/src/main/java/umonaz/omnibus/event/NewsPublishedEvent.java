package umonaz.omnibus.event;

import java.time.LocalDateTime;
import java.util.UUID;
import umonaz.omnibus.event.common.Event;

/**
 * 운영자가 소식을 게시했다는 사실. 이벤트 알림을 켠 사용자 전원에게 푸시가 나간다.
 *
 * <p>한 사람에게 가는 {@link PushRequestedEvent} 와 따로 둔다. 받는 사람이 정해져 있지 않고, 보낼지를 가르는 규칙(야간 전송
 * 제한)도 다르다.
 *
 * @param newsId 게시된 소식
 * @param title 소식 제목. 잠금화면 본문으로 쓴다
 * @param publishedAt 게시 시각(KST)
 */
public record NewsPublishedEvent(UUID newsId, String title, LocalDateTime publishedAt) implements Event {}
