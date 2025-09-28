package com.omnibus.web.rest.door.dto.request;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.domain.door.CurrentDoorDecoration;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentHandle;
import com.omnibus.domain.door.current.CurrentPaint;
import com.omnibus.domain.door.current.CurrentSign;
import com.omnibus.domain.door.vo.CurrentSignSettings;
import com.omnibus.infra.validator.CrudGroup.Create;
import com.omnibus.infra.validator.CrudGroup.Update;
import com.omnibus.web.rest.door.dto.nested.request.CurrentHandleRequest;
import com.omnibus.web.rest.door.dto.nested.request.CurrentPaintRequest;
import com.omnibus.web.rest.door.dto.nested.request.CurrentSignRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record DoorRequest(
    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String userId,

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
                          .userId(userId)
                          .currentHandleRequest(CurrentHandleRequest.toDefault())
                          .currentSignRequest(Arrays.asList(CurrentSignRequest.toDefault()).stream().collect(Collectors.toSet()))
                          .currentPaintRequest(CurrentPaintRequest.toDefault())
                          .build();
    }

    public boolean existsCurrentSignRequest(){
        return !currentSignRequest.stream().filter(currentSignRequest -> Objects.nonNull(currentSignRequest.signId())).toList().isEmpty();
    }


    public CurrentSign toCurrentSignEntity(){
        return CurrentSign.builder()
                              .sign(toCurrentSign())
                              .build();
    }

    public Map<UUID, CurrentSignSettings> toCurrentSign(){
        Map<UUID, CurrentSignSettings> sign;
        if(currentSignRequest.stream().filter(currentSignRequest -> Objects.nonNull(currentSignRequest.signId())).toList().isEmpty()){
            sign = Collections.emptyMap();
        }
        else{
            sign = currentSignRequest.stream()
                                      .collect(
                                          Collectors.toMap(request -> UUID.fromString(request.signId()), request -> CurrentSignSettings.builder().settings(request.settings()).build())
                                      );
        }

        return sign;
    }

} 