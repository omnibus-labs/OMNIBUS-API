package com.omnibus.web.rest.door.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door.Door;
import com.omnibus.infra.validator.CrudGroup.Create;
import com.omnibus.infra.validator.CrudGroup.Update;
import com.omnibus.web.rest.door.dto.nested.CurrentHandleRequest;
import com.omnibus.web.rest.door.dto.nested.CurrentPaintRequest;
import com.omnibus.web.rest.door.dto.nested.CurrentSignRequest;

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

    public Door toEntity(){
        return Door.builder()
                   .currentPaint(currentPaintRequest.toEntity())
                   .currentSign(currentSignRequest.toEntity())
                   .currentHandle(currentHandleRequest.toEntity())
                   .build();
    }
} 