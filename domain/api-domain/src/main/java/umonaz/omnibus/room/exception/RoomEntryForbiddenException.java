package umonaz.omnibus.room.exception;

import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

/**
 * 방문 권한에 막혀 타인의 방 데이터를 내려줄 수 없을 때 발생하는 예외.
 *
 * <p>사유별로 클래스를 나누지 않는 것은 사유가 방문 권한 설정에서 그대로 나오기 때문이다. 권한이 늘어도 {@link VisitPermission} 에 코드를
 * 달면 되고, 예외는 그대로 둔다.
 */
public final class RoomEntryForbiddenException extends BusinessException {

    public RoomEntryForbiddenException(final VisitPermission visitPermission) {
        super(visitPermission.getDeniedErrorCode());
    }
}
