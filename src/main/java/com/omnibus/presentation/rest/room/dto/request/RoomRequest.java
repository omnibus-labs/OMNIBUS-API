package com.omnibus.presentation.rest.room.dto.request;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.presentation.rest.room.dto.request.nested.CurrentFloorRequest;
import com.omnibus.presentation.rest.room.dto.request.nested.CurrentPropRequest;
import com.omnibus.presentation.rest.room.dto.request.nested.CurrentWallRequest;

import lombok.Builder;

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