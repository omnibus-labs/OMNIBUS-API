package umonaz.omnibus.room.projection;

import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

public record RoomEntry(boolean canEnter, String reasonCode) {

    public static RoomEntry of(final VisitPermission visitPermission, final boolean canEnter) {
        return new RoomEntry(canEnter, canEnter ? null : visitPermission.getDeniedReasonCode());
    }
}
