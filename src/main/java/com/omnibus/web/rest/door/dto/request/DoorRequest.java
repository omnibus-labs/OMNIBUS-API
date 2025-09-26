package com.omnibus.web.rest.door.dto.request;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door.Door;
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

    @JsonProperty("currentSign")
    CurrentSignRequest currentSignRequest
) {

    public static DoorRequest toDefault(String userId){
        return DoorRequest.builder()
                          .userId(userId)
                          .currentHandleRequest(CurrentHandleRequest.toDefault())
                          .currentSignRequest(CurrentSignRequest.toDefault())
                          .currentPaintRequest(CurrentPaintRequest.toDefault())
                          .build();
    }

    public Door toEntity(){
        return Door.builder()
                   .currentPaint(currentPaintRequest.toEntity())
                   .currentSign(List.of(currentSignRequest.toEntity()))
                   .currentHandle(currentHandleRequest.toEntity())
                   .build();
    }
} 