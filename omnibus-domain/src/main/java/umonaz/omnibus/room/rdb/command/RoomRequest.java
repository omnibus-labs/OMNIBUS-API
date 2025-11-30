package umonaz.omnibus.room.rdb.command;

import java.util.Objects;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.room.rdb.command.param.CurrentFloorParam;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.room.rdb.command.param.CurrentWallParam;

@Builder
public record RoomRequest(

    CurrentWallParam wallRequest,
    
    CurrentFloorParam floorRequest,

    Set<CurrentPropParam> currentPropRequests
) {
    
    public boolean existsCurrentWall(){
        return Objects.nonNull(wallRequest) && Objects.nonNull(wallRequest.wallId());
    }
    public boolean existsCurrentFloor(){
        return Objects.nonNull(floorRequest) && Objects.nonNull(floorRequest.floorId());
    }
    public boolean existsCurrentSign(){
        return Objects.nonNull(currentPropRequests) && !currentPropRequests.stream().filter(currentPropRequest -> Objects.nonNull(currentPropRequest.propId())).toList().isEmpty();
    }
}