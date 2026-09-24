package umonaz.omnibus.room.projection;

import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

/**
 * 방 입장 가부 판정 결과.
 *
 * @param canEnter 들어갈 수 있으면 true
 * @param reasonCode 막힌 사유. 들어갈 수 있으면 없다
 */
public record RoomEntry(boolean canEnter, String reasonCode) {

    public static RoomEntry of(final VisitPermission visitPermission, final boolean canEnter) {
        return new RoomEntry(canEnter, canEnter ? null : visitPermission.getDeniedReasonCode());
    }
}
