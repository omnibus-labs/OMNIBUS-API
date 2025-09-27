package com.omnibus.web.rest.door.dto.request;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.domain.door.CurrentDoorDecoration;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.current.CurrentHandle;
import com.omnibus.domain.door.current.CurrentPaint;
import com.omnibus.domain.door.current.CurrentSign;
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

    public Door toEntity(){
        CurrentDoorDecoration currentDoorDecoration = null;
        
        if(Objects.nonNull(currentPaintRequest)){
            currentDoorDecoration = currentPaintRequest.toEntity();
        }

        if(!currentSignRequest.isEmpty()){
            if(Objects.nonNull(currentDoorDecoration) && currentDoorDecoration instanceof CurrentSign currentSign){
                currentDoorDecoration = currentSign.toBuilder()
                                                   .sign(CurrentSignRequest.toSign(currentSignRequest))
                                                   .build();
            }
            else{
                currentDoorDecoration = CurrentSignRequest.toEntity(currentSignRequest);
            }
        }
        if(Objects.nonNull(currentHandleRequest)){
            if(Objects.nonNull(currentDoorDecoration) && currentDoorDecoration instanceof CurrentHandle currentHandle){
                currentDoorDecoration = currentHandle.toBuilder()
                                                     .handle(currentHandleRequest.toEntity().getHandle())
                                                     .build();
            }
            else{
                currentDoorDecoration = currentHandleRequest.toEntity();
            }
        }

        
        if(Objects.nonNull(currentDoorDecoration)){
            return Door.builder()
                       .currentDoorDecoration(currentDoorDecoration)
                       .build();
        }
        else{
            return Door.builder().build();
        }
    }
} 