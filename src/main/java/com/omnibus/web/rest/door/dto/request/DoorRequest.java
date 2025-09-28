package com.omnibus.web.rest.door.dto.request;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.domain.door.vo.CurrentSignSettings;
import com.omnibus.web.rest.door.dto.nested.request.CurrentHandleRequest;
import com.omnibus.web.rest.door.dto.nested.request.CurrentPaintRequest;
import com.omnibus.web.rest.door.dto.nested.request.CurrentSignRequest;
import lombok.Builder;

@Builder
public record DoorRequest(

    @JsonProperty("currentPaint")
    CurrentPaintRequest currentPaintRequest,

    @JsonProperty("currentHandle")
    CurrentHandleRequest currentHandleRequest,

    @JsonDeserialize(as = LinkedHashSet.class)
    @JsonProperty("currentSign")
    Set<CurrentSignRequest> currentSignRequest
) {

    public static DoorRequest toDefault(String userId){
        return DoorRequest.builder()
                          .currentHandleRequest(CurrentHandleRequest.toDefault())
                          .currentSignRequest(Arrays.asList(CurrentSignRequest.toDefault()).stream().collect(Collectors.toSet()))
                          .currentPaintRequest(CurrentPaintRequest.toDefault())
                          .build();
    }

    public boolean existsCurrentHandle(){
        return Objects.nonNull(currentHandleRequest) && Objects.nonNull(currentHandleRequest.handleId());
    }
    public boolean existsCurrentPaint(){
        return Objects.nonNull(currentPaintRequest) && Objects.nonNull(currentPaintRequest.paintId());
    }
    public boolean existsCurrentSignRequest(){
        return Objects.nonNull(currentSignRequest) && !currentSignRequest.stream().filter(currentSignRequest -> Objects.nonNull(currentSignRequest.signId())).toList().isEmpty();
    }


    public Map<UUID, CurrentSignSettings> toCurrentSign(){
        return currentSignRequest.stream()
                                 .collect(
                                     Collectors.toMap(request -> UUID.fromString(request.signId()), request -> CurrentSignSettings.builder().settings(request.settings()).build())
                                 );
    }

} 