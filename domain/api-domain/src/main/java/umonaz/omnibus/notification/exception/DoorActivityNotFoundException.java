package umonaz.omnibus.notification.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.notification.NotificationErrorCode;

/**
 * 없는 문 활동 알림을 지우려 할 때 발생하는 예외.
 *
 * <p>남의 알림에도 같은 코드를 낸다. 알림함은 받는 사람만 다루는 목록이라 「내 것이 아니다」와 「없다」를 가를 이유가 없고,
 * 나누어 답하면 id 를 바꿔 가며 넣어 보는 것만으로 남의 알림이 존재하는지 알 수 있다. 조회 자체를 받는 사람으로 좁혀
 * 두 경우가 애초에 같은 결과로 떨어지게 한다.
 */
public final class DoorActivityNotFoundException extends BusinessException {

    public DoorActivityNotFoundException() {
        super(NotificationErrorCode.DOOR_ACTIVITY_NOT_FOUND);
    }
}
