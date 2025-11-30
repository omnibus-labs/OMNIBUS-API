package umonaz.omnibus.room.request;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Builder;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.request.nested.CurrentFloorRequest;
import umonaz.omnibus.room.request.nested.CurrentPropRequest;
import umonaz.omnibus.room.request.nested.CurrentWallRequest;

@Builder
public record RoomRequest(

    @JsonProperty(value = "caseWall")
    CurrentWallRequest wallRequest,
    
    @JsonProperty(value = "caseFloor")
    CurrentFloorRequest floorRequest,

    @JsonProperty(value = "caseProp")
    @JsonDeserialize(as = LinkedHashSet.class)
    Set<CurrentPropRequest> currentPropRequests
) {
    
    public RoomCommand toCommand(){
        return RoomCommand.builder()
                          .wallParam(wallRequest.toParam())
                          .floorParam(floorRequest.toParam())
                          .currentPropParams(
                                currentPropRequests.stream()
                                                   .map(CurrentPropRequest::toParam)
                                                   .collect(Collectors.toSet())
                          )
                          .build();
    }
}