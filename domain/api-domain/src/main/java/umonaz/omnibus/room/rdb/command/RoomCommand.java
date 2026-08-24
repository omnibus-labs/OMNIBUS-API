package umonaz.omnibus.room.rdb.command;

import java.util.Objects;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.room.rdb.command.param.CurrentFloorParam;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.room.rdb.command.param.CurrentWallParam;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

@Builder
public record RoomCommand(
        CurrentWallParam wallParam,
        CurrentFloorParam floorParam,
        Set<CurrentPropParam> currentPropParams,
        VisitPermission visitPermission) {

    public boolean existsCurrentWall() {
        return Objects.nonNull(wallParam) && Objects.nonNull(wallParam.wallId());
    }

    public boolean existsCurrentFloor() {
        return Objects.nonNull(floorParam) && Objects.nonNull(floorParam.floorId());
    }

    public boolean existsVisitPermission() {
        return Objects.nonNull(visitPermission);
    }

    public boolean existsCurrentSign() {
        return Objects.nonNull(currentPropParams)
                && !currentPropParams.stream()
                        .filter(currentPropRequest -> Objects.nonNull(currentPropRequest.propId()))
                        .toList()
                        .isEmpty();
    }
}
