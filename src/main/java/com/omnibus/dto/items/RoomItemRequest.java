package com.omnibus.dto.items;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.common.CrudGroup.Update;
import com.omnibus.common.annotation.DefaultFieldContraint;
import com.omnibus.domain.items.RoomItem;

import jakarta.validation.constraints.NotNull;

public record RoomItemRequest(
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Update.class
        }
    )
    String id,

    @JsonProperty("interior_item_id")
    @DefaultFieldContraint
    String interioirItemId,

    @DefaultFieldContraint
    @JsonProperty("position_x")
    Double positionY,

    @DefaultFieldContraint
    @JsonProperty("position_y")
    Double positionX,

    @DefaultFieldContraint
    Double scale,

    @DefaultFieldContraint
    @JsonProperty("z_Index")
    Integer zIndex
) {

    public RoomItem toEntity(){
        return RoomItem.builder()
            .id(UUID.fromString(id))
            .positionY(positionY)
            .positionX(positionX)
            .scale(scale)
            .zIndex(zIndex)
            .build();
            
    }
}